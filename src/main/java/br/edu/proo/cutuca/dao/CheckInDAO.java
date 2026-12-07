package br.edu.proo.cutuca.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.util.ConnectionFactory;
import br.edu.proo.cutuca.vo.CheckInVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class CheckInDAO implements GenericDAO<CheckInVO, Long> {

    private static final String SQL_SELECT_BASE
            = "SELECT c.id, c.data, c.hora, u.id AS usuario_id, u.nome, u.email, u.senha_hash, u.data_cadastro "
            + "FROM checkin c JOIN usuario u ON u.id = c.usuario_id ";

    private static final String SQL_INSERIR
            = "INSERT INTO checkin (usuario_id, data, hora) VALUES (?, ?, ?)";
    private static final String SQL_BUSCAR_POR_ID
            = SQL_SELECT_BASE + "WHERE c.id = ?";
    private static final String SQL_LISTAR_TODOS
            = SQL_SELECT_BASE + "ORDER BY c.data DESC, c.hora DESC";
    private static final String SQL_LISTAR_POR_USUARIO
            = SQL_SELECT_BASE + "WHERE c.usuario_id = ? ORDER BY c.data DESC";
    private static final String SQL_ATUALIZAR
            = "UPDATE checkin SET data = ?, hora = ? WHERE id = ?";
    private static final String SQL_EXCLUIR
            = "DELETE FROM checkin WHERE id = ?";
    private static final String SQL_EXISTE
            = "SELECT 1 FROM checkin WHERE usuario_id = ? AND data = ?";
    private static final String SQL_CONTAR_NO_MES
            = "SELECT COUNT(*) FROM checkin WHERE usuario_id = ? AND data BETWEEN ? AND ?";
    private static final String SQL_CONTAR_NO_MES_POR_USUARIO
            = "SELECT usuario_id, COUNT(*) AS total FROM checkin WHERE data BETWEEN ? AND ? GROUP BY usuario_id";

    private final ConnectionFactory fabrica = ConnectionFactory.getInstance();

    @Override
    public CheckInVO inserir(CheckInVO checkIn) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection(); PreparedStatement comando = conexao.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            comando.setLong(1, checkIn.getUsuario().getId());
            comando.setObject(2, checkIn.getData());
            comando.setObject(3, checkIn.getHora());
            comando.executeUpdate();

            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    checkIn.setId(chaves.getLong(1));
                }
            }
            return checkIn;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir check-in.", e);
        }
    }

    @Override
    public Optional<CheckInVO> buscarPorId(Long id) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection(); PreparedStatement comando = conexao.prepareStatement(SQL_BUSCAR_POR_ID)) {

            comando.setLong(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapear(resultado));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar check-in " + id + ".", e);
        }
    }

    @Override
    public List<CheckInVO> listarTodos() throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection(); PreparedStatement comando = conexao.prepareStatement(SQL_LISTAR_TODOS); ResultSet resultado = comando.executeQuery()) {

            return mapearLista(resultado);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar check-ins.", e);
        }
    }

    @Override
    public void atualizar(CheckInVO checkIn) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection(); PreparedStatement comando = conexao.prepareStatement(SQL_ATUALIZAR)) {

            comando.setObject(1, checkIn.getData());
            comando.setObject(2, checkIn.getHora());
            comando.setLong(3, checkIn.getId());

            if (comando.executeUpdate() == 0) {
                throw new PersistenciaException("Check-in " + checkIn.getId() + " não existe.", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar check-in.", e);
        }
    }

    @Override
    public void excluir(Long id) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection(); PreparedStatement comando = conexao.prepareStatement(SQL_EXCLUIR)) {

            comando.setLong(1, id);
            comando.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir check-in " + id + ".", e);
        }
    }

    public List<CheckInVO> listarPorUsuario(Long usuarioId) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection(); PreparedStatement comando = conexao.prepareStatement(SQL_LISTAR_POR_USUARIO)) {

            comando.setLong(1, usuarioId);
            try (ResultSet resultado = comando.executeQuery()) {
                return mapearLista(resultado);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar check-ins do usuário.", e);
        }
    }

    public boolean existeCheckIn(Long usuarioId, LocalDate data) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection(); PreparedStatement comando = conexao.prepareStatement(SQL_EXISTE)) {

            comando.setLong(1, usuarioId);
            comando.setObject(2, data);
            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar check-in.", e);
        }
    }

    public int contarNoMes(Long usuarioId, YearMonth mes) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection(); PreparedStatement comando = conexao.prepareStatement(SQL_CONTAR_NO_MES)) {

            comando.setLong(1, usuarioId);
            comando.setObject(2, mes.atDay(1));
            comando.setObject(3, mes.atEndOfMonth());
            try (ResultSet resultado = comando.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao contar check-ins do mês.", e);
        }
    }

    public Map<Long, Integer> contarNoMesPorUsuario(YearMonth mes) throws PersistenciaException {
        Map<Long, Integer> totais = new HashMap<>();
        try (Connection conexao = fabrica.getConnection(); PreparedStatement comando = conexao.prepareStatement(SQL_CONTAR_NO_MES_POR_USUARIO)) {

            comando.setObject(1, mes.atDay(1));
            comando.setObject(2, mes.atEndOfMonth());
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    totais.put(resultado.getLong("usuario_id"), resultado.getInt("total"));
                }
            }
            return totais;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao contar check-ins por usuário.", e);
        }
    }

    private List<CheckInVO> mapearLista(ResultSet resultado) throws SQLException {
        List<CheckInVO> checkIns = new ArrayList<>();
        while (resultado.next()) {
            checkIns.add(mapear(resultado));
        }
        return checkIns;
    }

    private CheckInVO mapear(ResultSet resultado) throws SQLException {
        UsuarioVO usuario = new UsuarioVO(
                resultado.getLong("usuario_id"),
                resultado.getString("nome"),
                resultado.getString("email"),
                resultado.getString("senha_hash"),
                resultado.getObject("data_cadastro", LocalDate.class));

        return new CheckInVO(
                resultado.getLong("id"),
                usuario,
                resultado.getObject("data", LocalDate.class),
                resultado.getObject("hora", LocalTime.class));
    }
}
