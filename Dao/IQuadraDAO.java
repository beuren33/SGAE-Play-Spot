package Dao;

import model.Quadra;
import java.util.List;
import java.util.Optional;

public interface IQuadraDAO {

    Quadra salvar(Quadra quadra);
    List<Quadra> listarTodos();
    Optional<Quadra> buscarPorId(int id);
    void excluir(int id);
    Quadra atualizar(Quadra quadra);
    List<Quadra> buscarPorTipo(Quadra.TipoQuadra tipo);
    List<Quadra> listarDisponiveis();
    boolean quadraTemReservas(int idQuadra);
}