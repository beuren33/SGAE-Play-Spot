package Dao;

import Dao.IUsuarioDAO;
import model.Usuario;
import Connection.ConexaoBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioDAO implements IUsuarioDAO {

    @Override
    public Usuario salvar(Usuario usuario) {
        try {
            String sql = "INSERT INTO usuario (nome, email, senha, tipo, cpf, telefone) VALUES (?, ?, ?, ?, ?, ?)";

            Connection conn = ConexaoBD.getInstance();
            PreparedStatement stmt = null;
            ResultSet rs = null;

            try {
                stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                stmt.setString(1, usuario.getNome());
                stmt.setString(2, usuario.getEmail());
                stmt.setString(3, usuario.getSenha());
                stmt.setString(4, usuario.getTipo().name());
                stmt.setString(5, usuario.getCpf());
                stmt.setString(6, usuario.getTelefone());

                stmt.executeUpdate();

                rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    usuario.setId(rs.getInt(1));
                }

                return usuario;

            } finally {
                fecharRecursos(stmt, rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar usuário", e);
        }
    }

    @Override
    public List<Usuario> listarTodos() {
        try {
            String sql = "SELECT * FROM usuario ORDER BY nome";
            List<Usuario> usuarios = new ArrayList<>();

            Connection conn = ConexaoBD.getInstance();
            PreparedStatement stmt = null;
            ResultSet rs = null;

            try {
                stmt = conn.prepareStatement(sql);
                rs = stmt.executeQuery();

                while (rs.next()) {
                    usuarios.add(resultSetParaUsuario(rs));
                }

                return usuarios;

            } finally {
                fecharRecursos(stmt, rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar usuários", e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(int id) {
        try {
            String sql = "SELECT * FROM usuario WHERE id = ?";
            Usuario usuario = null;

            Connection conn = ConexaoBD.getInstance();
            PreparedStatement stmt = null;
            ResultSet rs = null;

            try {
                stmt = conn.prepareStatement(sql);
                stmt.setInt(1, id);
                rs = stmt.executeQuery();

                if (rs.next()) {
                    usuario = resultSetParaUsuario(rs);
                }

                return Optional.ofNullable(usuario);

            } finally {
                fecharRecursos(stmt, rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar usuário por ID", e);
        }
    }

    @Override
    public void excluir(int id) {
        try {
            String sql = "DELETE FROM usuario WHERE id = ?";

            Connection conn = ConexaoBD.getInstance();
            PreparedStatement stmt = null;

            try {
                stmt = conn.prepareStatement(sql);
                stmt.setInt(1, id);
                stmt.executeUpdate();

            } finally {
                fecharRecursos(stmt, null);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir usuário", e);
        }
    }


    public Usuario atualizar(Usuario usuario) {
        try {
            String sql = "UPDATE usuario SET nome = ?, email = ?, senha = ?, tipo = ?, cpf = ?, telefone = ? WHERE id = ?";

            Connection conn = ConexaoBD.getInstance();
            PreparedStatement stmt = null;

            try {
                stmt = conn.prepareStatement(sql);
                stmt.setString(1, usuario.getNome());
                stmt.setString(2, usuario.getEmail());
                stmt.setString(3, usuario.getSenha());
                stmt.setString(4, usuario.getTipo().name());
                stmt.setString(5, usuario.getCpf());
                stmt.setString(6, usuario.getTelefone());
                stmt.setInt(7, usuario.getId());

                stmt.executeUpdate();

                return usuario;

            } finally {
                fecharRecursos(stmt, null);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar usuário", e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorEmailSenha(String email, String senha) {
        try {
            System.out.println("DAO - Buscando: " + email + " / " + senha);

            String sql = "SELECT * FROM usuario WHERE email = ? AND senha = ?";
            Usuario usuario = null;

            Connection conn = ConexaoBD.getInstance();
            PreparedStatement stmt = null;
            ResultSet rs = null;

            try {
                stmt = conn.prepareStatement(sql);
                stmt.setString(1, email);
                stmt.setString(2, senha);
                rs = stmt.executeQuery();

                if (rs.next()) {
                    usuario = resultSetParaUsuario(rs);
                    System.out.println("DAO - Usuário encontrado: " + usuario.getNome());
                } else {
                    System.out.println("DAO - Nenhum usuário encontrado");
                }

                return Optional.ofNullable(usuario);

            } finally {
                fecharRecursos(stmt, rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar usuário por email e senha", e);
        }
    }

    @Override
    public boolean emailExiste(String email) {
        try {
            String sql = "SELECT COUNT(*) FROM usuario WHERE email = ?";

            Connection conn = ConexaoBD.getInstance();
            PreparedStatement stmt = null;
            ResultSet rs = null;

            try {
                stmt = conn.prepareStatement(sql);
                stmt.setString(1, email);
                rs = stmt.executeQuery();

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }

                return false;

            } finally {
                fecharRecursos(stmt, rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao verificar existência de email", e);
        }
    }

    private Usuario resultSetParaUsuario(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("id"));
        usuario.setNome(rs.getString("nome"));
        usuario.setEmail(rs.getString("email"));
        usuario.setSenha(rs.getString("senha"));
        usuario.setTipo(Usuario.TipoUsuario.valueOf(rs.getString("tipo")));
        usuario.setCpf(rs.getString("cpf"));
        usuario.setTelefone(rs.getString("telefone"));

        Timestamp timestamp = rs.getTimestamp("data_cadastro");
        if (timestamp != null) {
            usuario.setDataCadastro(timestamp.toLocalDateTime());
        }

        return usuario;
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