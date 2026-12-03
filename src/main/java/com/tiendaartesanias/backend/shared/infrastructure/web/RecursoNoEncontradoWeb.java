package com.tiendaartesanias.backend.shared.infrastructure.web;

public class RecursoNoEncontradoWeb extends RuntimeException {

    public RecursoNoEncontradoWeb(String mensaje) {
        super(mensaje);
    }
}
