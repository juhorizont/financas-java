package br.edu.ifsc.fln.financas.dao;

import br.edu.ifsc.fln.financas.model.Usuario;
import br.edu.ifsc.fln.financas.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;



public class UsuarioDAO implements CrudDAO<Usuario> {

    @Override
    public void inserir(Usuario usuario) throws DAOException {
        String sql = "INSERT INTO usuario (nome, cpf) VALUES (?, ?)";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getCPF());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    usuario.setId(chaves.getInt(1));   // o banco gerou o id, guardamos no objeto
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao inserir o usuario.", e);
        }
    }

    @Override
    public List<Usuario> listar() throws DAOException {
        String sql = "SELECT id, nome, cpf FROM usuario ORDER BY nome";
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montarUsuario(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar os usuarios.", e);
        }
        return lista;
    }

    @Override
    public Usuario buscarPorId(int id) throws DAOException {
        String sql = "SELECT id, nome, cpf FROM usuario WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarUsuario(rs);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar o usuario.", e);
        }
        return null;   // nao achou
    }

    @Override
    public void atualizar(Usuario usuario) throws DAOException {
        String sql = "UPDATE usuario SET nome = ?, cpf = ? WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getCPF());
            ps.setInt(3, usuario.getId());
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Usuario nao encontrado (id " + usuario.getId() + ").");
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar o usuario.", e);
        }
    }

    @Override
    public void excluir(int id) throws DAOException {
        String sql = "DELETE FROM usuario WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Usuario nao encontrado (id " + id + ").");
            }
        } catch (SQLException e) {
            throw new DAOException("Nao foi possivel excluir o usuario. "
                    + "Verifique se ele nao tem receitas ou despesas cadastradas.", e);
        }
    }

    public Usuario buscarPorCpf(String cpf) throws DAOException {
        String sql = "SELECT id, nome, cpf FROM usuario WHERE cpf = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cpf);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarUsuario(rs);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar o usuario por CPF.", e);
        }
        return null;
    }
    // transforma em um objeto Usuario
    private Usuario montarUsuario(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("cpf"));
    }
}