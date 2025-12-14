package util;

import model.Usuario;

public class SessaoUsuario {
    private static SessaoUsuario instance;
    private Usuario usuarioLogado;

    private SessaoUsuario() {}

    public static SessaoUsuario getInstance() {
        if (instance == null) {
            instance = new SessaoUsuario();
        }
        return instance;
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }
    public void setUsuarioLogado(Usuario usuario) {
        this.usuarioLogado = usuario;
    }

    public void logout() {
        this.usuarioLogado = null;
    }

    public boolean isAdmin() {
        return usuarioLogado != null && usuarioLogado.getTipo() == Usuario.TipoUsuario.ADMIN;
    }

    public boolean isCliente() {
        return usuarioLogado != null && usuarioLogado.getTipo() == Usuario.TipoUsuario.CLIENTE;
    }

    public boolean isLogado() {
        return usuarioLogado != null;
    }
}