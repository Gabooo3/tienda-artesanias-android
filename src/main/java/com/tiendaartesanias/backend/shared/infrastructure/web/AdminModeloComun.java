package com.tiendaartesanias.backend.shared.infrastructure.web;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@ControllerAdvice(basePackages = {
    "com.tiendaartesanias.backend.shared.infrastructure.web",
    "com.tiendaartesanias.backend.catalogo.infrastructure.in.web",
    "com.tiendaartesanias.backend.ventas.infrastructure.in.web"
})
public class AdminModeloComun {

    @ModelAttribute("email")
    public String email(Principal principal) {
        return principal == null ? "" : principal.getName();
    }
}
