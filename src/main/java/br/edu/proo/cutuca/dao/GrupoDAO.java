package br.edu.proo.cutuca.dao;

import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.util.ConnectionFactory;
import br.edu.proo.cutuca.vo.GrupoVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GrupoDAO implements GenericDAO<GrupoVO, Long> {

    private static final String SQL_INSERIR =
            "INSERT INTO grupo (nome, descricao) VALUES (?, ?)";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id, nome, descricao FROM grupo WHERE id = ?";
    private static final String SQL_BUSCAR_POR_NOME =
            "SELECT id, nome, descricao FROM grupo WHERE nome = ?";
    private static final String SQL_LISTAR_TODOS =
            "SELECT id, nome, descricao FROM grupo ORDER BY nome";
    private static final String SQL_LISTAR_POR_MEMBRO =
            "SELECT g.id, g.nome, g.descricao FROM grupo g "
                    + "JOIN grupo_membro gm ON gm.grupo_id = g.id "
                    + "WHERE gm.usuario_id = ? ORDER BY g.nome";
    private static final String SQL_ATUALIZAR =
            "UPDATE grupo SET nome = ?, descricao = ? WHERE id = ?";
    private static final String SQL_EXCLUIR_POSTS =
            "DELETE FROM post_grupo WHERE grupo_id = ?";
    private static final String SQL_EXCLUIR_MEMBROS =
            "DELETE FROM grupo_membro WHERE grupo_id = ?";
    private static final String SQL_EXCLUIR =
            "DELETE FROM grupo WHERE id = ?";
    private static final String SQL_LISTAR_MEMBROS =
            "SELECT u.id, u.nome, u.email, u.senha_hash, u.data_cadastro FROM usuario u "
                    + "JOIN grupo_membro gm ON gm.usuario_id = u.id "
                    + "WHERE gm.grupo_id = ? ORDER BY u.nome";
    private static final String SQL_ADICIONAR_MEMBRO =
            "INSERT INTO grupo_membro (grupo_id, usuario_id) VALUES (?, ?)";
    private static final String SQL_REMOVER_MEMBRO =
            "DELETE FROM grupo_membro WHERE grupo_id = ? AND usuario_id = ?";
    private static final String SQL_EH_MEMBRO =
            "SELECT 1 FROM grupo_membro WHERE grupo_id = ? AND usuario_id = ?";

    private final ConnectionFactory fabrica = ConnectionFactory.getInstance();

    @Override
    public GrupoVO inserir(GrupoVO grupo) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            comando.setString(1, grupo.getNome());
            comando.setString(2, grupo.getDescricao());
            comando.executeUpdate();

            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    grupo.setId(chaves.getLong(1));
                }
            }
            return grupo;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir grupo.", e);
        }
    }

    @Override
    public Optional<GrupoVO> buscarPorId(Long id) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_BUSCAR_POR_ID)) {

            comando.setLong(1, id);
            return buscarUm(conexao, comando);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar grupo " + id + ".", e);
        }
    }

    @Override
    public List<GrupoVO> listarTodos() throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_LISTAR_TODOS)) {

            return buscarVarios(conexao, comando);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar grupos.", e);
        }
    }

    @Override
    public void atualizar(GrupoVO grupo) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_ATUALIZAR)) {

            comando.setString(1, grupo.getNome());
            comando.setString(2, grupo.getDescricao());
            comando.setLong(3, grupo.getId());

            if (comando.executeUpdate() == 0) {
                throw new PersistenciaException("Grupo " + grupo.getId() + " não existe.", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar grupo.", e);
        }
    }

    @Override
    public void excluir(Long id) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection()) {
            conexao.setAutoCommit(false);
            try (PreparedStatement posts = conexao.prepareStatement(SQL_EXCLUIR_POSTS);
                 PreparedStatement membros = conexao.prepareStatement(SQL_EXCLUIR_MEMBROS);
                 PreparedStatement grupo = conexao.prepareStatement(SQL_EXCLUIR)) {

                posts.setLong(1, id);
                posts.executeUpdate();
                membros.setLong(1, id);
                membros.executeUpdate();
                grupo.setLong(1, id);
                grupo.executeUpdate();

                conexao.commit();
            } catch (SQLException e) {
                conexao.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir grupo " + id + ".", e);
        }
    }

    public Optional<GrupoVO> buscarPorNome(String nome) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_BUSCAR_POR_NOME)) {

            comando.setString(1, nome.trim());
            return buscarUm(conexao, comando);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar grupo pelo nome.", e);
        }
    }

    public List<GrupoVO> listarPorMembro(Long usuarioId) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_LISTAR_POR_MEMBRO)) {

            comando.setLong(1, usuarioId);
            return buscarVarios(conexao, comando);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar grupos do usuário.", e);
        }
    }

    public void adicionarMembro(Long grupoId, Long usuarioId) throws PersistenciaException {
        executarMembro(SQL_ADICIONAR_MEMBRO, grupoId, usuarioId, "Erro ao adicionar membro.");
    }

    public void removerMembro(Long grupoId, Long usuarioId) throws PersistenciaException {
        executarMembro(SQL_REMOVER_MEMBRO, grupoId, usuarioId, "Erro ao remover membro.");
    }

    public boolean ehMembro(Long grupoId, Long usuarioId) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_EH_MEMBRO)) {

            comando.setLong(1, grupoId);
            comando.setLong(2, usuarioId);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar membro.", e);
        }
    }

    private void executarMembro(String sql, Long grupoId, Long usuarioId, String mensagemErro)
            throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setLong(1, grupoId);
            comando.setLong(2, usuarioId);
            comando.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException(mensagemErro, e);
        }
    }

    private Optional<GrupoVO> buscarUm(Connection conexao, PreparedStatement comando) throws SQLException {
        try (ResultSet resultado = comando.executeQuery()) {
            if (resultado.next()) {
                return Optional.of(carregarMembros(conexao, mapear(resultado)));
            }
            return Optional.empty();
        }
    }

    private List<GrupoVO> buscarVarios(Connection conexao, PreparedStatement comando) throws SQLException {
        List<GrupoVO> grupos = new ArrayList<>();
        try (ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                grupos.add(mapear(resultado));
            }
        }
        for (GrupoVO grupo : grupos) {
            carregarMembros(conexao, grupo);
        }
        return grupos;
    }

    private GrupoVO carregarMembros(Connection conexao, GrupoVO grupo) throws SQLException {
        try (PreparedStatement comando = conexao.prepareStatement(SQL_LISTAR_MEMBROS)) {
            comando.setLong(1, grupo.getId());
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    grupo.adicionarMembro(mapearUsuario(resultado));
                }
            }
        }
        return grupo;
    }

    private GrupoVO mapear(ResultSet resultado) throws SQLException {
        return new GrupoVO(
                resultado.getLong("id"),
                resultado.getString("nome"),
                resultado.getString("descricao"));
    }

    private UsuarioVO mapearUsuario(ResultSet resultado) throws SQLException {
        return new UsuarioVO(
                resultado.getLong("id"),
                resultado.getString("nome"),
                resultado.getString("email"),
                resultado.getString("senha_hash"),
                resultado.getObject("data_cadastro", LocalDate.class));
    }
}