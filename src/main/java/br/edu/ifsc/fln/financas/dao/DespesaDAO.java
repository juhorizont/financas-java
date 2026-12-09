package br.edu.ifsc.fln.financas.dao;

import br.edu.ifsc.fln.financas.model.Categoria;
import br.edu.ifsc.fln.financas.model.Despesa;
import br.edu.ifsc.fln.financas.model.StatusDespesa;
import br.edu.ifsc.fln.financas.model.Usuario;
import br.edu.ifsc.fln.financas.util.Conexao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class DespesaDAO implements CrudDAO<Despesa> {

    @Override
    public void inserir(Despesa despesa) throws DAOException {
        String sql = "INSERT INTO despesa (descricao, valor, data, status, id_categoria, id_usuario) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, despesa.getDescricao());
            ps.setDouble(2, despesa.getValor());
            ps.setDate(3, Date.valueOf(despesa.getData()));
            ps.setString(4, despesa.getStatus().name());
            ps.setInt(5, despesa.getCategoria().getId());
            ps.setInt(6, despesa.getUsuario().getId());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    despesa.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao inserir a despesa.", e);
        }
    }

    @Override
    public List<Despesa> listar() throws DAOException {
        String sql = "SELECT id, descricao, valor, data, status, id_categoria, id_usuario FROM despesa ORDER BY data";
        List<Despesa> lista = new ArrayList<>();
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montarDespesa(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar as despesas.", e);
        }
        return lista;
    }

    // as despesas de um usuario
    public List<Despesa> listarPorUsuario(Usuario usuario) throws DAOException {
        String sql = "SELECT id, descricao, valor, data, status, id_categoria, id_usuario FROM despesa WHERE id_usuario = ? ORDER BY data";
        List<Despesa> lista = new ArrayList<>();
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuario.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarDespesa(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar as despesas do usuario.", e);
        }
        return lista;
    }

    @Override
    public Despesa buscarPorId(int id) throws DAOException {
        String sql = "SELECT id, descricao, valor, data, status, id_categoria, id_usuario FROM despesa WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarDespesa(rs);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar a despesa.", e);
        }
        return null;
    }

    @Override
    public void atualizar(Despesa despesa) throws DAOException {
        String sql = "UPDATE despesa SET descricao = ?, valor = ?, data = ?, status = ?, id_categoria = ?, id_usuario = ? WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, despesa.getDescricao());
            ps.setDouble(2, despesa.getValor());
            ps.setDate(3, Date.valueOf(despesa.getData()));
            ps.setString(4, despesa.getStatus().name());
            ps.setInt(5, despesa.getCategoria().getId());
            ps.setInt(6, despesa.getUsuario().getId());
            ps.setInt(7, despesa.getId());
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Despesa nao encontrada (id " + despesa.getId() + ").");
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar a despesa.", e);
        }
    }

    @Override
    public void excluir(int id) throws DAOException {
        String sql = "DELETE FROM despesa WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Despesa nao encontrada (id " + id + ").");
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir a despesa.", e);
        }
    }

    // transforma em um objeto Despesa
    private Despesa montarDespesa(ResultSet rs) throws SQLException, DAOException {
        Despesa despesa = new Despesa();
        despesa.setId(rs.getInt("id"));
        despesa.setDescricao(rs.getString("descricao"));
        despesa.setValor(rs.getDouble("valor"));
        despesa.setData(rs.getDate("data").toLocalDate());
        despesa.setStatus(StatusDespesa.valueOf(rs.getString("status")));
        // pede a categoria inteira pro DAO de categoria (sem JOIN)
        Categoria categoria = new CategoriaDAO().buscarPorId(rs.getInt("id_categoria"));
        despesa.setCategoria(categoria);
        // o usuario entra so com o id (o que a tabela tem)
        Usuario dono = new Usuario();
        dono.setId(rs.getInt("id_usuario"));
        despesa.setUsuario(dono);
        return despesa;
    }
}