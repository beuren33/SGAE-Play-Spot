package Dao;

import model.Usuario;
import java.util.List;
import java.util.Optional;

public interface IUsuarioDAO {

    Usuario salvar(Usuario usuario);
    List<Usuario> listarTodos();
    Optional<Usuario> buscarPorId(int id);
    void excluir(int id);
    Usuario atualizar(Usuario usuario);
    Optional<Usuario> buscarPorEmailSenha(String email, String senha);
    boolean emailExiste(String email);
}