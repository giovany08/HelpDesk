package com.mycompany.helpdeskk;

import Model.Usuario;

/** Guarda o usuario logado enquanto o sistema esta aberto. */
public class Sessao {

    private static Usuario usuario;

    public static void iniciar(Usuario u) {
        usuario = u;
    }

    public static Usuario getUsuario() {
        return usuario;
    }

    public static boolean isAdmin() {
        return usuario != null && "ADMINISTRADOR".equalsIgnoreCase(usuario.getPerfil());
    }
}
