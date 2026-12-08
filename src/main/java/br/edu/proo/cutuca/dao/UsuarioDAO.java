package br.edu.proo.cutuca.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.util.ConnectionFactory;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class UsuarioDAO implements GenericDAO<UsuarioVO, Long> {

    private static final String SQL_INSERIR
            = "INSERT INTO usuario (nome, email, senha_hash, data_cadastro) VALUES (?, ?, ?, ?)";
    private static final String SQL_BUSCAR_POR_NOME_OU_EMAIL
            = "SELECT id, nome, email, senha_hash, data_cadastro FROM usuario " + "WHERE LOWER(nome) LIKE ? OR email LIKE ? ORDER BY nome";
    private static final String SQL_BUSCAR_POR_ID
            = "SELECT id, nome, email, senha_hash, data_cadastro FROM usuario WHERE id = ?";
    private static final String SQL_BUSCAR_POR_EMAIL
            = "SELECT id, nome, email, senha_hash, data_cadastro FROM usuario WHERE email = ?";
    private static final String SQL_LISTAR_TODOS
            = "SELECT id, nome, email, senha_hash, data_cadastro FROM usuario ORDER BY nome";
    private static final String SQL_ATUALIZAR
            = "UPDATE usuario SET nome = ?, email = ?, senha_hash = ? WHERE id = ?";
    private static final String SQL_EXCLUIR
            = "DELETE FROM usuario WHERE id = ?";
    private static final String SQL_APAGAR_DESCANSO
            = "DELETE FROM dia_descanso WHERE usuario_id = ?";
    private static final String SQL_INSERIR_DESCANSO
            = "INSERT INTO dia_descanso (usuario_id, dia_semana) VALUES (?, ?)";
    private static final String SQL_LISTAR_DESCANSO
            = "SELECT dia_semana FROM dia_descanso WHERE usuario_id = ?";

    private final ConnectionFactory fabrica = ConnectionFactory.getInstance();

    @Override
    public UsuarioVO inserir(UsuarioVO usuario) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection(); PreparedStatement comando = conexao.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            comando.setString(1, usuario.getNome());
            comando.setString(2, usuario.getEmail());
            comando.setString(3, usuario.getSenhaHash());
            comando.setObject(4, usuario.getDataCadastro());
            comando.executeUpdate();

            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    usuario.setId(chaves.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir usuário.", e);
        }

        salvarDiasDescanso(usuario.getId(), usuario.getDiasDescanso());
        return usuario;
    }

    @Override
    public Optional<UsuarioVO> buscarPorId(Long id) throws PersistenciaException {
        return buscarUm(SQL_BUSCAR_POR_ID, id);
    }

    @Override
    public List<UsuarioVO> listarTodos() throws PersistenciaException {
        List<UsuarioVO> usuarios = new ArrayList<>();
        try (Connection conexao = fabrica.getConnection(); PreparedStatement comando = conexao.prepareStatement(SQL_LISTAR_TODOS); ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                usuarios.add(mapear(resultado));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar usuários.", e);
        }

        for (UsuarioVO usuario : usuarios) {
            usuario.setDiasDescanso(listarDiasDescanso(usuario.getId()));
        }
        return usuarios;
    }

    @Override
    public void atualizar(UsuarioVO usuario) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection(); PreparedStatement comando = conexao.prepareStatement(SQL_ATUALIZAR)) {

            comando.setString(1, usuario.getNome());
            comando.setString(2, usuario.getEmail());
            comando.setString(3, usuario.getSenhaHash());
            comando.setLong(4, usuario.getId());

            if (comando.executeUpdate() == 0) {
                throw new PersistenciaException("Usuário " + usuario.getId() + " não existe.", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar usuário.", e);
        }

        salvarDiasDescanso(usuario.getId(), usuario.getDiasDescanso());
    }

    @Override
    public void excluir(Long id) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection(); PreparedStatement comando = conexao.prepareStatement(SQL_EXCLUIR)) {

            comando.setLong(1, id);
            comando.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir usuário.", e);
        }
    }

    public Optional<UsuarioVO> buscarPorEmail(String email) throws PersistenciaException {
        return buscarUm(SQL_BUSCAR_POR_EMAIL, email.trim().toLowerCase());
    }

    public List<UsuarioVO> buscarPorNomeOuEmail(String termo) throws PersistenciaException {
        String padrao = "%" + termo.trim().toLowerCase() + "%";
        List<UsuarioVO> encontrados = new ArrayList<>();
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_BUSCAR_POR_NOME_OU_EMAIL)) {

            comando.setString(1, padrao);
            comando.setString(2, padrao);
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    encontrados.add(mapear(resultado));
                }
            }
            return encontrados;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar usuários.", e);
        }
    }

    public void salvarDiasDescanso(Long usuarioId, Set<DayOfWeek> dias) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection()) {
            conexao.setAutoCommit(false); // transação: tudo ou nada
            try (PreparedStatement apagar = conexao.prepareStatement(SQL_APAGAR_DESCANSO); PreparedStatement inserir = conexao.prepareStatement(SQL_INSERIR_DESCANSO)) {

                apagar.setLong(1, usuarioId);
                apagar.executeUpdate();

                for (DayOfWeek dia : dias) {
                    inserir.setLong(1, usuarioId);
                    inserir.setString(2, dia.name());
                    inserir.addBatch();
                }
                inserir.executeBatch();
                conexao.commit();
            } catch (SQLException e) {
                conexao.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar dias de descanso.", e);
        }
    }

    public Set<DayOfWeek> listarDiasDescanso(Long usuarioId) throws PersistenciaException {
        Set<DayOfWeek> dias = EnumSet.noneOf(DayOfWeek.class);
        try (Connection conexao = fabrica.getConnection(); PreparedStatement comando = conexao.prepareStatement(SQL_LISTAR_DESCANSO)) {

            comando.setLong(1, usuarioId);
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    dias.add(DayOfWeek.valueOf(resultado.getString("dia_semana")));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar dias de descanso.", e);
        }
        return dias;
    }

    private Optional<UsuarioVO> buscarUm(String sql, Object parametro) throws PersistenciaException {
        UsuarioVO usuario = null;
        try (Connection conexao = fabrica.getConnection(); PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setObject(1, parametro);
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    usuario = mapear(resultado);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar usuário.", e);
        }

        if (usuario == null) {
            return Optional.empty();
        }
        usuario.setDiasDescanso(listarDiasDescanso(usuario.getId()));
        return Optional.of(usuario);
    }

    private UsuarioVO mapear(ResultSet resultado) throws SQLException {
        return new UsuarioVO(
                resultado.getLong("id"),
                resultado.getString("nome"),
                resultado.getString("email"),
                resultado.getString("senha_hash"),
                resultado.getObject("data_cadastro", LocalDate.class));
    }
}
