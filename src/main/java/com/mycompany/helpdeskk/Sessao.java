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

    public static int getId() {
        return usuario == null ? 0 : usuario.getIdUsuario();
    }

    public static boolean isTecnico() {
        return usuario != null && "TECNICO".equalsIgnoreCase(usuario.getPerfil());
    }

    public static boolean isFuncionario() {
        return usuario != null && "FUNCIONARIO".equalsIgnoreCase(usuario.getPerfil());
    }

    public static boolean isAdmin() {
        return usuario != null && "ADMINISTRADOR".equalsIgnoreCase(usuario.getPerfil());
    }
}
