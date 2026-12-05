package br.edu.ifsc.fln.financas.dao;

import br.edu.ifsc.fln.financas.model.Categoria;
import br.edu.ifsc.fln.financas.model.Grupo;
import br.edu.ifsc.fln.financas.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// DAO da Categoria: todo o SQL de categoria fica aqui e em nenhum outro lugar.
// Pressupõe a tabela: categoria (id INT AUTO_INCREMENT, nome VARCHAR, grupo ENUM/VARCHAR)
// Se o seu script tiver outros nomes de tabela/coluna, ajuste só as strings SQL abaixo.
public class CategoriaDAO implements CrudDAO<Categoria> {

    // ----- Create -----
    @Override
    public void inserir(Categoria categoria) throws DAOException {
        String sql = "INSERT INTO categoria (nome, grupo) VALUES (?, ?)";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, categoria.getNome());
            ps.setString(2, categoria.getGrupo().name());   // enum -> texto
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    categoria.setId(chaves.getInt(1));       // id gerado pelo AUTO_INCREMENT
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao inserir a categoria.", e);
        }
    }

    // ----- Read -----
    @Override
    public List<Categoria> listar() throws DAOException {
        String sql = "SELECT id, nome, grupo FROM categoria ORDER BY nome";
        List<Categoria> lista = new ArrayList<>();
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montarCategoria(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar as categorias.", e);
        }
        return lista;
    }


    public List<Categoria> listar(Grupo grupo) throws DAOException {
        String sql = "SELECT id, nome, grupo FROM categoria WHERE grupo = ? ORDER BY nome";
        List<Categoria> lista = new ArrayList<>();
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, grupo.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarCategoria(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar as categorias do grupo " + grupo + ".", e);
        }
        return lista;
    }

    @Override
    public Categoria buscarPorId(int id) throws DAOException {
        String sql = "SELECT id, nome, grupo FROM categoria WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarCategoria(rs);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar a categoria.", e);
        }
        return null;
    }

    @Override
    public void atualizar(Categoria categoria) throws DAOException {
        String sql = "UPDATE categoria SET nome = ?, grupo = ? WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, categoria.getNome());
            ps.setString(2, categoria.getGrupo().name());
            ps.setInt(3, categoria.getId());
            if (ps.executeUpdate() == 0) {                   // nenhuma linha alterada
                throw new DAOException("Categoria não encontrada (id " + categoria.getId() + ").");
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar a categoria.", e);
        }
    }

    @Override
    public void excluir(int id) throws DAOException {
        String sql = "DELETE FROM categoria WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Categoria não encontrada (id " + id + ").");
            }
        } catch (SQLException e) {

            throw new DAOException("Não foi possível excluir a categoria. "
                    + "Verifique se ela não está sendo usada por alguma despesa.", e);
        }
    }

    private Categoria montarCategoria(ResultSet rs) throws SQLException {
        return new Categoria(
                rs.getInt("id"),
                rs.getString("nome"),
                Grupo.valueOf(rs.getString("grupo")));       // texto -> enum
    }
}