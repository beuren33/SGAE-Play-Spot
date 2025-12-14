package Dao;

import model.Reserva;
import model.Usuario;
import model.Quadra;
import Connection.ConexaoBD;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReservaDAO implements IReservaDAO {

    @Override
    public Reserva salvar(Reserva reserva) {
        String sql = "INSERT INTO reserva (id_cliente, id_quadra, data_reserva, hora_inicio, hora_fim, valor_total, status) VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, reserva.getCliente().getId());
            stmt.setInt(2, reserva.getQuadra().getId());
            stmt.setDate(3, Date.valueOf(reserva.getDataReserva()));
            stmt.setTime(4, Time.valueOf(reserva.getHoraInicio()));
            stmt.setTime(5, Time.valueOf(reserva.getHoraFim()));
            stmt.setDouble(6, reserva.getValorTotal());
            stmt.setString(7, reserva.getStatus().name());

            stmt.executeUpdate();

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                reserva.setId(rs.getInt(1));
            }

            return reserva;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar reserva", e);
        } finally {
            fecharRecursos(stmt, rs);
        }
    }

    @Override
    public List<Reserva> listarTodos() {
        try {
            String sql = "SELECT r.*, u.nome as cliente_nome, u.email as cliente_email, q.nome as quadra_nome, q.tipo as quadra_tipo, q.valor_hora " +
                    "FROM reserva r " +
                    "INNER JOIN usuario u ON r.id_cliente = u.id " +
                    "INNER JOIN quadra q ON r.id_quadra = q.id " +
                    "ORDER BY r.data_reserva DESC, r.hora_inicio DESC";

            return executarConsultaReserva(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar reservas", e);
        }
    }

    @Override
    public Optional<Reserva> buscarPorId(int id) {
        String sql = "SELECT r.*, u.nome as cliente_nome, u.email as cliente_email, q.nome as quadra_nome, q.tipo as quadra_tipo, q.valor_hora " +
                "FROM reserva r " +
                "INNER JOIN usuario u ON r.id_cliente = u.id " +
                "INNER JOIN quadra q ON r.id_quadra = q.id " +
                "WHERE r.id = ?";
        Reserva reserva = null;

        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                reserva = resultSetParaReserva(rs);
            }

            return Optional.ofNullable(reserva);

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar reserva por ID", e);
        } finally {
            fecharRecursos(stmt, rs);
        }
    }

    @Override
    public void excluir(int id) {
        String sql = "DELETE FROM reserva WHERE id = ?";

        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;

        try {
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.executeUpdate();

            System.out.println("Reserva " + id + " excluída do banco.");

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir reserva", e);
        } finally {
            fecharRecursos(stmt, null);
        }
    }

    @Override
    public Reserva atualizar(Reserva reserva) {
        String sql = "UPDATE reserva SET id_cliente = ?, id_quadra = ?, data_reserva = ?, hora_inicio = ?, hora_fim = ?, valor_total = ?, status = ? WHERE id = ?";

        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;

        try {
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, reserva.getCliente().getId());
            stmt.setInt(2, reserva.getQuadra().getId());
            stmt.setDate(3, Date.valueOf(reserva.getDataReserva()));
            stmt.setTime(4, Time.valueOf(reserva.getHoraInicio()));
            stmt.setTime(5, Time.valueOf(reserva.getHoraFim()));
            stmt.setDouble(6, reserva.getValorTotal());
            stmt.setString(7, reserva.getStatus().name());
            stmt.setInt(8, reserva.getId());

            stmt.executeUpdate();

            return reserva;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar reserva", e);
        } finally {
            fecharRecursos(stmt, null);
        }
    }

    @Override
    public List<Reserva> buscarPorCliente(int idCliente) {
        String sql = "SELECT r.*, u.nome as cliente_nome, u.email as cliente_email, q.nome as quadra_nome, q.tipo as quadra_tipo, q.valor_hora " +
                "FROM reserva r " +
                "INNER JOIN usuario u ON r.id_cliente = u.id " +
                "INNER JOIN quadra q ON r.id_quadra = q.id " +
                "WHERE r.id_cliente = ? " +
                "ORDER BY r.data_reserva DESC, r.hora_inicio DESC";

        List<Reserva> reservas = new ArrayList<>();
        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idCliente);
            rs = stmt.executeQuery();

            while (rs.next()) {
                reservas.add(resultSetParaReserva(rs));
            }

            return reservas;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar reservas por cliente", e);
        } finally {
            fecharRecursos(stmt, rs);
        }
    }

    @Override
    public List<Reserva> buscarPorData(LocalDate data) {
        String sql = "SELECT r.*, u.nome as cliente_nome, u.email as cliente_email, q.nome as quadra_nome, q.tipo as quadra_tipo, q.valor_hora " +
                "FROM reserva r " +
                "INNER JOIN usuario u ON r.id_cliente = u.id " +
                "INNER JOIN quadra q ON r.id_quadra = q.id " +
                "WHERE r.data_reserva = ? AND r.status = 'CONFIRMADA' " +
                "ORDER BY r.hora_inicio";

        List<Reserva> reservas = new ArrayList<>();
        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = conn.prepareStatement(sql);
            stmt.setDate(1, Date.valueOf(data));
            rs = stmt.executeQuery();

            while (rs.next()) {
                reservas.add(resultSetParaReserva(rs));
            }

            return reservas;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar reservas por data", e);
        } finally {
            fecharRecursos(stmt, rs);
        }
    }

    @Override
    public void cancelarReserva(int id) {
        String sql = "UPDATE reserva SET status = 'CANCELADA' WHERE id = ?";
        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;
        try {
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            int linhasAfetadas = stmt.executeUpdate();
            System.out.println("Reserva " + id + " cancelada. Linhas afetadas: " + linhasAfetadas);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao cancelar reserva", e);
        } finally {
            fecharRecursos(stmt, null);
        }
    }

    @Override
    public boolean verificarConflitoHorario(int idQuadra, LocalDate data, LocalTime inicio, LocalTime fim, int idReservaExcluir) {
        try {
            List<Reserva> todasReservas = listarTodos();
            for (Reserva r : todasReservas) {
                if (r.getId() != idReservaExcluir &&
                        r.getQuadra().getId() == idQuadra &&
                        r.getDataReserva().equals(data) &&
                        r.getStatus() == Reserva.StatusReserva.CONFIRMADA) {

                    // Lógica CORRETA: conflito se:
                    // - Nova reserva começa DURANTE uma reserva existente, OU
                    // - Nova reserva termina DURANTE uma reserva existente, OU
                    // - Nova reserva engloba completamente uma reserva existente
                    if (inicio.isBefore(r.getHoraFim()) && fim.isAfter(r.getHoraInicio())) {
                        return true; // CONFLITO
                    }
                }
            }
            return false; // Sem conflito
        } catch (Exception e) {
            throw new RuntimeException("Erro ao verificar conflito de horário", e);
        }
    }

    @Override
    public double calcularValorTotal(int idQuadra, LocalTime horaInicio, LocalTime horaFim) {
        try {
            QuadraDAO quadraDAO = new QuadraDAO();
            Optional<Quadra> quadra = quadraDAO.buscarPorId(idQuadra);

            if (quadra.isPresent()) {
                long minutos = java.time.Duration.between(horaInicio, horaFim).toMinutes();
                double horas = minutos / 60.0;
                return horas * quadra.get().getValorHora();
            }

            return 0.0;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao calcular valor total", e);
        }
    }

    @Override
    public int contarReservasPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        String sql = "SELECT COUNT(*) FROM reserva WHERE data_reserva BETWEEN ? AND ? AND status = 'CONFIRMADA'";

        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = conn.prepareStatement(sql);
            stmt.setDate(1, Date.valueOf(dataInicio));
            stmt.setDate(2, Date.valueOf(dataFim));
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao contar reservas por período", e);
        } finally {
            fecharRecursos(stmt, rs);
        }
    }

    @Override
    public List<Object[]> obterQuadrasMaisUtilizadas() {
        String sql = "SELECT q.nome, COUNT(r.id) as total_reservas " +
                "FROM quadra q LEFT JOIN reserva r ON q.id = r.id_quadra " +
                "WHERE r.status = 'CONFIRMADA' " +
                "GROUP BY q.id, q.nome " +
                "ORDER BY total_reservas DESC";

        List<Object[]> resultado = new ArrayList<>();
        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                Object[] linha = new Object[2];
                linha[0] = rs.getString("nome");
                linha[1] = rs.getInt("total_reservas");
                resultado.add(linha);
            }

            return resultado;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao obter quadras mais utilizadas", e);
        } finally {
            fecharRecursos(stmt, rs);
        }
    }

    private List<Reserva> executarConsultaReserva(String sql) throws SQLException {
        List<Reserva> reservas = new ArrayList<>();
        Connection conn = ConexaoBD.getInstance();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                reservas.add(resultSetParaReserva(rs));
            }

            return reservas;

        } finally {
            fecharRecursos(stmt, rs);
        }
    }

    private Reserva resultSetParaReserva(ResultSet rs) throws SQLException {
        Reserva reserva = new Reserva();
        reserva.setId(rs.getInt("id"));

        Usuario cliente = new Usuario();
        cliente.setId(rs.getInt("id_cliente"));
        cliente.setNome(rs.getString("cliente_nome"));
        cliente.setEmail(rs.getString("cliente_email"));
        reserva.setCliente(cliente);

        Quadra quadra = new Quadra();
        quadra.setId(rs.getInt("id_quadra"));
        quadra.setNome(rs.getString("quadra_nome"));
        quadra.setTipo(Quadra.TipoQuadra.valueOf(rs.getString("quadra_tipo")));
        quadra.setValorHora(rs.getDouble("valor_hora"));
        reserva.setQuadra(quadra);

        reserva.setDataReserva(rs.getDate("data_reserva").toLocalDate());
        reserva.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
        reserva.setHoraFim(rs.getTime("hora_fim").toLocalTime());
        reserva.setValorTotal(rs.getDouble("valor_total"));
        reserva.setStatus(Reserva.StatusReserva.valueOf(rs.getString("status")));

        Timestamp timestamp = rs.getTimestamp("data_criacao");
        if (timestamp != null) {
            reserva.setDataCriacao(timestamp.toLocalDateTime());
        }

        return reserva;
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