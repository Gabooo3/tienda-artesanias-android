package com.tiendaartesanias.backend.shared.infrastructure.web;

import com.tiendaartesanias.backend.shared.domain.ZonaHoraria;
import com.tiendaartesanias.backend.ventas.domain.EstadoPedido;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component("fmt")
public class FormatoAdmin {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm").withZone(ZonaHoraria.CHILE);

    public String precio(BigDecimal valor) {
        if (valor == null) return "";
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.forLanguageTag("es-CL"));
        simbolos.setGroupingSeparator('.');
        return "$" + new DecimalFormat("#,##0", simbolos).format(valor);
    }

    public String fecha(Instant instante) {
        return instante == null ? "" : FECHA.format(instante);
    }

    public String estado(EstadoPedido estado) {
        if (estado == null) return "";
        return switch (estado) {
            case PENDIENTE -> "Pendiente";
            case EN_PREPARACION -> "En preparación";
            case LISTO -> "Listo para entrega";
            case ENTREGADO -> "Entregado";
            case CANCELADO -> "Cancelado";
        };
    }

    public String claseEstado(EstadoPedido estado) {
        if (estado == null) return "bg-secondary";
        return switch (estado) {
            case PENDIENTE -> "bg-warning text-dark";
            case EN_PREPARACION -> "bg-info text-dark";
            case LISTO -> "bg-primary";
            case ENTREGADO -> "bg-success";
            case CANCELADO -> "bg-danger";
        };
    }
}
