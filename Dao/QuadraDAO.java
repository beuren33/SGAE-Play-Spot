package Dao;

import model.Quadra;
import Connection.ConexaoBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class QuadraDAO implements IQuadraDAO {

    @Override
    public Quadra salvar(Quadra quadra) {
        String sql = "INSERT INTO quadra (nome, tipo, valor_hora, descricao, disponivel) VALUES (?, ?, ?, ?, ?)";
        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, quadra.getNome());
            stmt.setString(2, quadra.getTipo().name());
            stmt.setDouble(3, quadra.getValorHora());
            stmt.setString(4, quadra.getDescricao());
            stmt.setBoolean(5, quadra.isDisponivel());

            stmt.executeUpdate();

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                quadra.setId(rs.getInt(1));
            }

            return quadra;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar quadra", e);
        } finally {
            fecharRecursos(stmt, rs);
        }
    }

    @Override
    public List<Quadra> listarTodos() {
        String sql = "SELECT * FROM quadra ORDER BY nome";
        List<Quadra> quadras = new ArrayList<>();

        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                quadras.add(resultSetParaQuadra(rs));
            }

            return quadras;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar quadras", e);
        } finally {
            fecharRecursos(stmt, rs);
        }
    }

    @Override
    public Optional<Quadra> buscarPorId(int id) {
        String sql = "SELECT * FROM quadra WHERE id = ?";
        Quadra quadra = null;

        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                quadra = resultSetParaQuadra(rs);
            }

            return Optional.ofNullable(quadra);

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar quadra por ID", e);
        } finally {
            fecharRecursos(stmt, rs);
        }
    }

    @Override
    public void excluir(int id) {
        String sql = "DELETE FROM quadra WHERE id = ?";

        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;

        try {
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            int linhasAfetadas = stmt.executeUpdate();
            System.out.println("Quadra " + id + " excluída. Linhas afetadas: " + linhasAfetadas);

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir quadra", e);
        } finally {
            fecharRecursos(stmt, null);
        }
    }

    @Override
    public Quadra atualizar(Quadra quadra) {
        String sql = "UPDATE quadra SET nome = ?, tipo = ?, valor_hora = ?, descricao = ?, disponivel = ? WHERE id = ?";
        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;

        try {
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, quadra.getNome());
            stmt.setString(2, quadra.getTipo().name());
            stmt.setDouble(3, quadra.getValorHora());
            stmt.setString(4, quadra.getDescricao());
            stmt.setBoolean(5, quadra.isDisponivel());
            stmt.setInt(6, quadra.getId());

            stmt.executeUpdate();

            return quadra;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar quadra", e);
        } finally {
            fecharRecursos(stmt, null);
        }
    }

    @Override
    public List<Quadra> buscarPorTipo(Quadra.TipoQuadra tipo) {
        String sql = "SELECT * FROM quadra WHERE tipo = ? AND disponivel = true ORDER BY nome";
        List<Quadra> quadras = new ArrayList<>();
        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, tipo.name());
            rs = stmt.executeQuery();

            while (rs.next()) {
                quadras.add(resultSetParaQuadra(rs));
            }

            return quadras;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar quadras por tipo", e);
        } finally {
            fecharRecursos(stmt, rs);
        }
    }

    @Override
    public List<Quadra> listarDisponiveis() {
        String sql = "SELECT * FROM quadra WHERE disponivel = true ORDER BY nome";
        List<Quadra> quadras = new ArrayList<>();
        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                quadras.add(resultSetParaQuadra(rs));
            }
            return quadras;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar quadras disponíveis", e);
        } finally {
            fecharRecursos(stmt, rs);
        }
    }

    @Override
    public boolean quadraTemReservas(int idQuadra) {
        String sql = "SELECT COUNT(*) FROM reserva WHERE id_quadra = ? AND status = 'CONFIRMADA'";
        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idQuadra);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao verificar se quadra tem reservas", e);
        } finally {
            fecharRecursos(stmt, rs);
        }
    }

    private Quadra resultSetParaQuadra(ResultSet rs) throws SQLException {
        Quadra quadra = new Quadra();
        quadra.setId(rs.getInt("id"));
        quadra.setNome(rs.getString("nome"));
        quadra.setTipo(Quadra.TipoQuadra.valueOf(rs.getString("tipo")));
        quadra.setValorHora(rs.getDouble("valor_hora"));
        quadra.setDescricao(rs.getString("descricao"));
        quadra.setDisponivel(rs.getBoolean("disponivel"));
        return quadra;
    }

    private void fecharRecursos(PreparedStatement stmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
        } catch (SQLException e) {
            System.err.println("Erro ao fechar recursos: " + e.getMessage());
        }
    }
}