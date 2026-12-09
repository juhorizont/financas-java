package br.edu.ifsc.fln.financas.dao;

import br.edu.ifsc.fln.financas.model.Reserva;
import br.edu.ifsc.fln.financas.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAO implements CrudDAO<Reserva> {

    @Override
    public void inserir(Reserva reserva) throws DAOException {
        String sql = "INSERT INTO reserva (nome, saldo) VALUES (?, ?)";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, reserva.getNome());
            ps.setDouble(2, reserva.getSaldo());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    reserva.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao inserir a reserva.", e);
        }
    }

    @Override
    public List<Reserva> listar() throws DAOException {
        String sql = "SELECT id, nome, saldo FROM reserva ORDER BY nome";
        List<Reserva> lista = new ArrayList<>();
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montarReserva(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar as reservas.", e);
        }
        return lista;
    }

    @Override
    public Reserva buscarPorId(int id) throws DAOException {
        String sql = "SELECT id, nome, saldo FROM reserva WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarReserva(rs);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar a reserva.", e);
        }
        return null;
    }

    @Override
    public void atualizar(Reserva reserva) throws DAOException {
        String sql = "UPDATE reserva SET nome = ?, saldo = ? WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, reserva.getNome());
            ps.setDouble(2, reserva.getSaldo());
            ps.setInt(3, reserva.getId());
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Reserva não encontrada (id " + reserva.getId() + ").");
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar a reserva.", e);
        }
    }

    @Override
    public void excluir(int id) throws DAOException {
        String sql = "DELETE FROM reserva WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Reserva não encontrada (id " + id + ").");
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir a reserva.", e);
        }
    }

    // transforma a linha do banco em um objeto Reserva
    private Reserva montarReserva(ResultSet rs) throws SQLException {
        return new Reserva(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getDouble("saldo"));
    }
}