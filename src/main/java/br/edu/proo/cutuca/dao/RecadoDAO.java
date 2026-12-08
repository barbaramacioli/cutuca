package br.edu.proo.cutuca.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.util.ConnectionFactory;
import br.edu.proo.cutuca.vo.RecadoVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class RecadoDAO implements GenericDAO<RecadoVO, Long> {

    private static final String SQL_SELECT_BASE =
            "SELECT r.id, r.texto, r.data_hora, "
                    + "au.id AS au_id, au.nome AS au_nome, au.email AS au_email, "
                    + "au.senha_hash AS au_senha_hash, au.data_cadastro AS au_data_cadastro, "
                    + "de.id AS de_id, de.nome AS de_nome, de.email AS de_email, "
                    + "de.senha_hash AS de_senha_hash, de.data_cadastro AS de_data_cadastro "
                    + "FROM recado r "
                    + "JOIN usuario au ON au.id = r.autor_id "
                    + "JOIN usuario de ON de.id = r.destinatario_id ";

    private static final String SQL_INSERIR =
            "INSERT INTO recado (autor_id, destinatario_id, texto, data_hora) VALUES (?, ?, ?, ?)";
    private static final String SQL_BUSCAR_POR_ID =
            SQL_SELECT_BASE + "WHERE r.id = ?";
    private static final String SQL_LISTAR_TODOS =
            SQL_SELECT_BASE + "ORDER BY r.data_hora DESC";
    private static final String SQL_LISTAR_POR_MURAL =
            SQL_SELECT_BASE + "WHERE r.destinatario_id = ? ORDER BY r.data_hora DESC";
    private static final String SQL_ATUALIZAR =
            "UPDATE recado SET texto = ? WHERE id = ?";
    private static final String SQL_EXCLUIR =
            "DELETE FROM recado WHERE id = ?";
    private static final String SQL_EXISTE_RECADO_NO_DIA =
            "SELECT 1 FROM recado WHERE autor_id = ? AND destinatario_id = ? " + "AND data_hora >= ? AND data_hora < ?";

    private final ConnectionFactory fabrica = ConnectionFactory.getInstance();

    @Override
    public RecadoVO inserir(RecadoVO recado) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            comando.setLong(1, recado.getAutor().getId());
            comando.setLong(2, recado.getDestinatario().getId());
            comando.setString(3, recado.getTexto());
            comando.setObject(4, recado.getDataHora());
            comando.executeUpdate();

            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    recado.setId(chaves.getLong(1));
                }
            }
            return recado;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir recado.", e);
        }
    }

    @Override
    public Optional<RecadoVO> buscarPorId(Long id) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_BUSCAR_POR_ID)) {

            comando.setLong(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapear(resultado));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar recado " + id + ".", e);
        }
    }

    @Override
    public List<RecadoVO> listarTodos() throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_LISTAR_TODOS);
             ResultSet resultado = comando.executeQuery()) {

            return mapearLista(resultado);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar recados.", e);
        }
    }

    @Override
    public void atualizar(RecadoVO recado) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_ATUALIZAR)) {

            comando.setString(1, recado.getTexto());
            comando.setLong(2, recado.getId());

            if (comando.executeUpdate() == 0) {
                throw new PersistenciaException("Recado " + recado.getId() + " não existe.", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar recado.", e);
        }
    }

    @Override
    public void excluir(Long id) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_EXCLUIR)) {

            comando.setLong(1, id);
            comando.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir recado " + id + ".", e);
        }
    }

    public List<RecadoVO> listarPorMural(Long destinatarioId) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_LISTAR_POR_MURAL)) {

            comando.setLong(1, destinatarioId);
            try (ResultSet resultado = comando.executeQuery()) {
                return mapearLista(resultado);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar o mural.", e);
        }
    }

    public boolean existeRecadoNoDia(Long autorId, Long destinatarioId, LocalDate dia)
            throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_EXISTE_RECADO_NO_DIA)) {

            comando.setLong(1, autorId);
            comando.setLong(2, destinatarioId);
            comando.setObject(3, dia.atStartOfDay());
            comando.setObject(4, dia.plusDays(1).atStartOfDay());
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar recado do dia.", e);
        }
    }

    private List<RecadoVO> mapearLista(ResultSet resultado) throws SQLException {
        List<RecadoVO> recados = new ArrayList<>();
        while (resultado.next()) {
            recados.add(mapear(resultado));
        }
        return recados;
    }

    private RecadoVO mapear(ResultSet resultado) throws SQLException {
        return new RecadoVO(
                resultado.getLong("id"),
                mapearUsuario(resultado, "au_"),
                mapearUsuario(resultado, "de_"),
                resultado.getString("texto"),
                resultado.getObject("data_hora", LocalDateTime.class));
    }

    private UsuarioVO mapearUsuario(ResultSet resultado, String prefixo) throws SQLException {
        return new UsuarioVO(
                resultado.getLong(prefixo + "id"),
                resultado.getString(prefixo + "nome"),
                resultado.getString(prefixo + "email"),
                resultado.getString(prefixo + "senha_hash"),
                resultado.getObject(prefixo + "data_cadastro", LocalDate.class));
    }
}