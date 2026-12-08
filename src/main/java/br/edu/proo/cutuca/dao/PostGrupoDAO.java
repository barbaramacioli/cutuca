package br.edu.proo.cutuca.dao;

import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.util.ConnectionFactory;
import br.edu.proo.cutuca.vo.GrupoVO;
import br.edu.proo.cutuca.vo.PostGrupoVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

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

public class PostGrupoDAO implements GenericDAO<PostGrupoVO, Long> {

    private static final String SQL_SELECT_BASE =
            "SELECT p.id, p.texto, p.data_hora, "
                    + "g.id AS g_id, g.nome AS g_nome, g.descricao AS g_descricao, "
                    + "au.id AS au_id, au.nome AS au_nome, au.email AS au_email, "
                    + "au.senha_hash AS au_senha_hash, au.data_cadastro AS au_data_cadastro "
                    + "FROM post_grupo p "
                    + "JOIN grupo g ON g.id = p.grupo_id "
                    + "JOIN usuario au ON au.id = p.autor_id ";

    private static final String SQL_INSERIR =
            "INSERT INTO post_grupo (grupo_id, autor_id, texto, data_hora) VALUES (?, ?, ?, ?)";
    private static final String SQL_BUSCAR_POR_ID =
            SQL_SELECT_BASE + "WHERE p.id = ?";
    private static final String SQL_LISTAR_TODOS =
            SQL_SELECT_BASE + "ORDER BY p.data_hora DESC";
    private static final String SQL_LISTAR_POR_GRUPO =
            SQL_SELECT_BASE + "WHERE p.grupo_id = ? ORDER BY p.data_hora DESC";
    private static final String SQL_ATUALIZAR =
            "UPDATE post_grupo SET texto = ? WHERE id = ?";
    private static final String SQL_EXCLUIR =
            "DELETE FROM post_grupo WHERE id = ?";

    private final ConnectionFactory fabrica = ConnectionFactory.getInstance();

    @Override
    public PostGrupoVO inserir(PostGrupoVO post) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            comando.setLong(1, post.getGrupo().getId());
            comando.setLong(2, post.getAutor().getId());
            comando.setString(3, post.getTexto());
            comando.setObject(4, post.getDataHora());
            comando.executeUpdate();

            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    post.setId(chaves.getLong(1));
                }
            }
            return post;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir post.", e);
        }
    }

    @Override
    public Optional<PostGrupoVO> buscarPorId(Long id) throws PersistenciaException {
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
            throw new PersistenciaException("Erro ao buscar post " + id + ".", e);
        }
    }

    @Override
    public List<PostGrupoVO> listarTodos() throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_LISTAR_TODOS);
             ResultSet resultado = comando.executeQuery()) {

            return mapearLista(resultado);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar posts.", e);
        }
    }

    @Override
    public void atualizar(PostGrupoVO post) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_ATUALIZAR)) {

            comando.setString(1, post.getTexto());
            comando.setLong(2, post.getId());

            if (comando.executeUpdate() == 0) {
                throw new PersistenciaException("Post " + post.getId() + " não existe.", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar post.", e);
        }
    }

    @Override
    public void excluir(Long id) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_EXCLUIR)) {

            comando.setLong(1, id);
            comando.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir post " + id + ".", e);
        }
    }

    public List<PostGrupoVO> listarPorGrupo(Long grupoId) throws PersistenciaException {
        try (Connection conexao = fabrica.getConnection();
             PreparedStatement comando = conexao.prepareStatement(SQL_LISTAR_POR_GRUPO)) {

            comando.setLong(1, grupoId);
            try (ResultSet resultado = comando.executeQuery()) {
                return mapearLista(resultado);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar o mural do grupo.", e);
        }
    }

    private List<PostGrupoVO> mapearLista(ResultSet resultado) throws SQLException {
        List<PostGrupoVO> posts = new ArrayList<>();
        while (resultado.next()) {
            posts.add(mapear(resultado));
        }
        return posts;
    }

    private PostGrupoVO mapear(ResultSet resultado) throws SQLException {
        return new PostGrupoVO(
                resultado.getLong("id"),
                mapearUsuario(resultado, "au_"),
                mapearGrupo(resultado),
                resultado.getString("texto"),
                resultado.getObject("data_hora", LocalDateTime.class));
    }

    private GrupoVO mapearGrupo(ResultSet resultado) throws SQLException {
        return new GrupoVO(
                resultado.getLong("g_id"),
                resultado.getString("g_nome"),
                resultado.getString("g_descricao"));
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