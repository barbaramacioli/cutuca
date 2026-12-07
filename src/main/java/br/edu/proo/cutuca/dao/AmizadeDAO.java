package br.edu.proo.cutuca.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.util.ConnectionFactory;
import br.edu.proo.cutuca.vo.AmizadeVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class AmizadeDAO implements GenericDAO<AmizadeVO, Long> {

    private static final String SQL_SELECT_BASE =
            "SELECT c.id, "
                    + "u.id AS u_id, u.nome AS u_nome, u.email AS u_email, "
                    + "u.senha_hash AS u_senha_hash, u.data_cadastro AS u_data_cadastro, "
                    + "a.id AS a_id, a.nome AS a_nome, a.email AS a_email, "
                    + "a.senha_hash AS a_senha_hash, a.data_cadastro AS a_data_cadastro "
                    + "FROM conexao c "
                    + "JOIN usuario u ON u.id = c.usuario_id "
                    + "JOIN usuario a ON a.id = c.amigo_id ";
    private static final String SQL_INSERIR =
            "INSERT INTO conexao (usuario_id, amigo_id) VALUES (?, ?)";
    private static final String SQL_BUSCAR_POR_ID =
            SQL_SELECT_BASE + "WHERE c.id = ?";
    private static final String SQL_LISTAR_TODOS =
            SQL_SELECT_BASE + "ORDER BY c.id";
    private static final String SQL_ATUALIZAR =
            "UPDATE conexao SET usuario_id = ?, amigo_id = ? WHERE id = ?";
    private static final String SQL_EXCLUIR =
            "DELETE FROM conexao WHERE id = ?";
    private static final String SQL_SAO_AMIGOS =
            "SELECT 1 FROM conexao "
                    + "WHERE (usuario_id = ? AND amigo_id = ?) OR (usuario_id = ? AND amigo_id = ?)";
    private static final String SQL_EXCLUIR_PAR =
            "DELETE FROM conexao "
                    + "WHERE (usuario_id = ? AND amigo_id = ?) OR (usuario_id = ? AND amigo_id = ?)";
    private static final String SQL_LISTAR_AMIGOS =
            "SELECT u.id, u.nome, u.email, u.senha_hash, u.data_cadastro "
                    + "FROM conexao c "
                    + "JOIN usuario u ON u.id = CASE WHEN c.usuario_id = ? THEN c.amigo_id ELSE c.usuario_id END "
                    + "WHERE c.usuario_id = ? OR c.amigo_id = ? "
                    + "ORDER BY u.nome";
    private final ConnectionFactory fabrica = ConnectionFactory.getInstance();

    @Override
    public AmizadeVO inserir(AmizadeVO amizade) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            comando.setLong(1, amizade.getUsuario().getId());
            comando.setLong(2, amizade.getAmigo().getId());
            comando.executeUpdate();

            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    amizade.setId(chaves.getLong(1));
                }
            }
            return amizade;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir amizade.", e);
        }
    }

    @Override
    public Optional<AmizadeVO> buscarPorId(Long id) throws PersistenciaException {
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
            throw new PersistenciaException("Erro ao buscar amizade " + id + ".", e);
        }
    }

    @Override
    public List<AmizadeVO> listarTodos() throws PersistenciaException {
        List<AmizadeVO> amizades = new ArrayList<>();
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_LISTAR_TODOS);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                amizades.add(mapear(resultado));
            }
            return amizades;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar amizades.", e);
        }
    }

    @Override
    public void atualizar(AmizadeVO amizade) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_ATUALIZAR)) {

            comando.setLong(1, amizade.getUsuario().getId());
            comando.setLong(2, amizade.getAmigo().getId());
            comando.setLong(3, amizade.getId());

            if (comando.executeUpdate() == 0) {
                throw new PersistenciaException("Amizade " + amizade.getId() + " não existe.", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar amizade.", e);
        }
    }

    @Override
    public void excluir(Long id) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_EXCLUIR)) {

            comando.setLong(1, id);
            comando.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir amizade " + id + ".", e);
        }
    }

    public boolean saoAmigos(Long idA, Long idB) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_SAO_AMIGOS)) {

            preencherPar(comando, idA, idB);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar amizade.", e);
        }
    }

    public void excluirAmizade(Long idA, Long idB) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_EXCLUIR_PAR)) {

            preencherPar(comando, idA, idB);
            comando.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao desfazer amizade.", e);
        }
    }

    public List<UsuarioVO> listarAmigos(Long usuarioId) throws PersistenciaException {
        List<UsuarioVO> amigos = new ArrayList<>();
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_LISTAR_AMIGOS)) {

            comando.setLong(1, usuarioId);
            comando.setLong(2, usuarioId);
            comando.setLong(3, usuarioId);
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    amigos.add(mapearUsuario(resultado, ""));
                }
            }
            return amigos;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar amigos.", e);
        }
    }

    private void preencherPar(PreparedStatement comando, Long idA, Long idB) throws SQLException {
        comando.setLong(1, idA);
        comando.setLong(2, idB);
        comando.setLong(3, idB);
        comando.setLong(4, idA);
    }

    private AmizadeVO mapear(ResultSet resultado) throws SQLException {
        return new AmizadeVO(
                resultado.getLong("id"),
                mapearUsuario(resultado, "u_"),
                mapearUsuario(resultado, "a_"));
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