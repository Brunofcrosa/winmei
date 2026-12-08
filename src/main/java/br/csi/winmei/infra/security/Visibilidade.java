package br.csi.winmei.infra.security;

import org.springframework.security.core.context.SecurityContextHolder;

public final class Visibilidade {
    private Visibilidade() {}

    public static boolean administrador() {
        var autenticacao = SecurityContextHolder.getContext().getAuthentication();
        return autenticacao != null && autenticacao.isAuthenticated()
                && autenticacao.getAuthorities().stream()
                .anyMatch(autoridade -> autoridade.getAuthority().equals("ROLE_ADMIN"));
    }
}
