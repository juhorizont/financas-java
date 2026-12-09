package br.edu.ifsc.fln.financas.dao;

import br.edu.ifsc.fln.financas.model.Grupo;
import br.edu.ifsc.fln.financas.model.Receita;
import br.edu.ifsc.fln.financas.model.ReceitaTipo;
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

public class ReceitaDAO implements CrudDAO<Receita> {

    @Override
    public void inserir(Receita receita) throws DAOException {
        String sql = "INSERT INTO receita (nome, valor, data, tipo, grupo, id_usuario) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, receita.getNome());
            ps.setDouble(2, receita.getValor());
            ps.setDate(3, Date.valueOf(receita.getData()));
            ps.setString(4, receita.getTipo().name());
            ps.setString(5, receita.getGrupo() == null ? null : receita.getGrupo().name());
            ps.setInt(6, receita.getUsuario().getId());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    receita.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao inserir a receita.", e);
        }
    }

    @Override
    public List<Receita> listar() throws DAOException {
        String sql = "SELECT id, nome, valor, data, tipo, grupo, id_usuario FROM receita ORDER BY data";
        List<Receita> lista = new ArrayList<>();
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montarReceita(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar as receitas.", e);
        }
        return lista;
    }

    // as receitas de UM usuario
    public List<Receita> listarPorUsuario(Usuario usuario) throws DAOException {
        String sql = "SELECT id, nome, valor, data, tipo, grupo, id_usuario FROM receita WHERE id_usuario = ? ORDER BY data";
        List<Receita> lista = new ArrayList<>();
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuario.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarReceita(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar as receitas do usuario.", e);
        }
        return lista;
    }

    @Override
    public Receita buscarPorId(int id) throws DAOException {
        String sql = "SELECT id, nome, valor, data, tipo, grupo, id_usuario FROM receita WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarReceita(rs);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar a receita.", e);
        }
        return null;
    }

    @Override
    public void atualizar(Receita receita) throws DAOException {
        String sql = "UPDATE receita SET nome = ?, valor = ?, data = ?, tipo = ?, grupo = ?, id_usuario = ? WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, receita.getNome());
            ps.setDouble(2, receita.getValor());
            ps.setDate(3, Date.valueOf(receita.getData()));
            ps.setString(4, receita.getTipo().name());
            ps.setString(5, receita.getGrupo() == null ? null : receita.getGrupo().name());
            ps.setInt(6, receita.getUsuario().getId());
            ps.setInt(7, receita.getId());
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Receita nao encontrada (id " + receita.getId() + ").");
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar a receita.", e);
        }
    }

    @Override
    public void excluir(int id) throws DAOException {
        String sql = "DELETE FROM receita WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Receita não encontrada (id " + id + ").");
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir a receita.", e);
        }
    }

    // transforma a linha do banco em um objeto Receita
    private Receita montarReceita(ResultSet rs) throws SQLException {
        Receita receita = new Receita();
        receita.setId(rs.getInt("id"));
        receita.setNome(rs.getString("nome"));
        receita.setValor(rs.getDouble("valor"));
        receita.setData(rs.getDate("data").toLocalDate());
        receita.setTipo(ReceitaTipo.valueOf(rs.getString("tipo")));
        if (rs.getString("grupo") != null) {
            receita.setGrupo(Grupo.valueOf(rs.getString("grupo")));
        }
        // o usuario entra so com o id (o que a tabela tem)
        Usuario dono = new Usuario();
        dono.setId(rs.getInt("id_usuario"));
        receita.setUsuario(dono);
        return receita;
    }
}