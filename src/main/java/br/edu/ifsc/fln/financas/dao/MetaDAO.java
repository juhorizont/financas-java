package br.edu.ifsc.fln.financas.dao;

import br.edu.ifsc.fln.financas.model.Meta;
import br.edu.ifsc.fln.financas.model.Reserva;
import br.edu.ifsc.fln.financas.model.Usuario;
import br.edu.ifsc.fln.financas.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class MetaDAO implements CrudDAO<Meta> {

    @Override
    public void inserir(Meta meta) throws DAOException {
        // 1) grava a reserva da meta; ela ganha o id gerado
        new ReservaDAO().inserir(meta.getReserva());

        // 2) grava a meta apontando pra essa reserva e pro usuario
        String sql = "INSERT INTO meta (descricao, valor_alvo, prazo_meses, id_reserva, id_usuario) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, meta.getDescricao());
            ps.setDouble(2, meta.getValorAlvo());
            ps.setInt(3, meta.getPrazoMeses());
            ps.setInt(4, meta.getReserva().getId());
            ps.setInt(5, meta.getUsuario().getId());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    meta.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao inserir a meta.", e);
        }
    }

    @Override
    public List<Meta> listar() throws DAOException {
        String sql = "SELECT id, descricao, valor_alvo, prazo_meses, id_reserva, id_usuario FROM meta ORDER BY descricao";
        List<Meta> lista = new ArrayList<>();
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montarMeta(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar as metas.", e);
        }
        return lista;
    }

    // as metas de UM usuario (igual ao listarPorUsuario de receita/despesa)
    public List<Meta> listarPorUsuario(Usuario usuario) throws DAOException {
        String sql = "SELECT id, descricao, valor_alvo, prazo_meses, id_reserva, id_usuario FROM meta WHERE id_usuario = ? ORDER BY descricao";
        List<Meta> lista = new ArrayList<>();
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuario.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarMeta(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar as metas do usuario.", e);
        }
        return lista;
    }

    @Override
    public Meta buscarPorId(int id) throws DAOException {
        String sql = "SELECT id, descricao, valor_alvo, prazo_meses, id_reserva, id_usuario FROM meta WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarMeta(rs);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar a meta.", e);
        }
        return null;
    }

    @Override
    public void atualizar(Meta meta) throws DAOException {
        String sql = "UPDATE meta SET descricao = ?, valor_alvo = ?, prazo_meses = ? WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, meta.getDescricao());
            ps.setDouble(2, meta.getValorAlvo());
            ps.setInt(3, meta.getPrazoMeses());
            ps.setInt(4, meta.getId());
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Meta não encontrada (id " + meta.getId() + ").");
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar a meta.", e);
        }
    }

    @Override
    public void excluir(int id) throws DAOException {
        String sql = "DELETE FROM meta WHERE id = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Meta não encontrada (id " + id + ").");
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir a meta.", e);
        }
    }

    // monta a Meta e carrega a reserva dela (pedindo pro ReservaDAO)
    private Meta montarMeta(ResultSet rs) throws SQLException, DAOException {
        Reserva reserva = new ReservaDAO().buscarPorId(rs.getInt("id_reserva"));

        Usuario dono = new Usuario();
        dono.setId(rs.getInt("id_usuario"));

        return new Meta(
                rs.getInt("id"),
                rs.getString("descricao"),
                rs.getDouble("valor_alvo"),
                rs.getInt("prazo_meses"),
                reserva,
                dono);
    }
}