package com.tiendaartesanias.backend.shared.infrastructure.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.servlet.http.HttpServletResponse;

@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice(basePackages = {
    "com.tiendaartesanias.backend.shared.infrastructure.web",
    "com.tiendaartesanias.backend.catalogo.infrastructure.in.web",
    "com.tiendaartesanias.backend.ventas.infrastructure.in.web"
})
public class AdminWebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(AdminWebExceptionHandler.class);

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String parametroInvalido(HttpServletResponse response, Model model) {
        return pagina(response, model, HttpStatus.BAD_REQUEST, "La dirección tiene un valor inválido.");
    }

    @ExceptionHandler(RecursoNoEncontradoWeb.class)
    public String noEncontrado(RecursoNoEncontradoWeb ex, HttpServletResponse response, Model model) {
        return pagina(response, model, HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public String general(Exception ex, HttpServletResponse response, Model model) {
        log.error("Error en el panel admin", ex);
        return pagina(response, model, HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado. Intenta nuevamente.");
    }

    private String pagina(HttpServletResponse response, Model model, HttpStatus status, String mensaje) {
        response.setStatus(status.value());
        model.addAttribute("status", status.value());
        model.addAttribute("mensaje", mensaje);
        return "admin/error";
    }
}
