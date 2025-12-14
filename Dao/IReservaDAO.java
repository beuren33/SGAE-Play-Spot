package Dao;

import model.Reserva;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface IReservaDAO {

    Reserva salvar(Reserva reserva);
    List<Reserva> listarTodos();
    Optional<Reserva> buscarPorId(int id);
    void excluir(int id);
    Reserva atualizar(Reserva reserva);
    List<Reserva> buscarPorCliente(int idCliente);
    List<Reserva> buscarPorData(LocalDate data);
    void cancelarReserva(int id);
    boolean verificarConflitoHorario(int idQuadra, LocalDate data, LocalTime inicio, LocalTime fim, int idReservaExcluir) throws SQLException;
    double calcularValorTotal(int idQuadra, LocalTime horaInicio, LocalTime horaFim);
    int contarReservasPorPeriodo(LocalDate dataInicio, LocalDate dataFim);
    List<Object[]> obterQuadrasMaisUtilizadas();
}