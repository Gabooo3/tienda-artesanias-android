package com.tiendaartesanias.backend.ventas.infrastructure.in.web;

import com.tiendaartesanias.backend.shared.domain.PageResult;
import com.tiendaartesanias.backend.shared.infrastructure.web.RecursoNoEncontradoWeb;
import com.tiendaartesanias.backend.ventas.application.GestionarPedidosAdmin;
import com.tiendaartesanias.backend.ventas.domain.EstadoPedido;
import com.tiendaartesanias.backend.ventas.domain.Pedido;
import com.tiendaartesanias.backend.ventas.domain.PedidoNoEncontradoException;
import com.tiendaartesanias.backend.ventas.domain.TransicionEstadoInvalidaException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/admin/pedidos")
public class AdminPedidoWebController {

    private static final int TAMANO = 20;

    private final GestionarPedidosAdmin pedidos;

    public AdminPedidoWebController(GestionarPedidosAdmin pedidos) {
        this.pedidos = pedidos;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String estado,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {
        EstadoPedido filtro = parsear(estado);
        PageResult<Pedido> resultado = pedidos.listar(filtro, page, TAMANO);
        model.addAttribute("pedidos", resultado);
        model.addAttribute("estados", EstadoPedido.values());
        model.addAttribute("estadoActual", filtro);
        return "admin/pedidos";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        Pedido pedido = buscar(id);
        List<EstadoPedido> siguientes = Arrays.stream(EstadoPedido.values())
            .filter(e -> pedido.getEstado().puedeTransicionarA(e))
            .toList();
        model.addAttribute("pedido", pedido);
        model.addAttribute("siguientes", siguientes);
        return "admin/pedido-detalle";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id,
                                @RequestParam String estado,
                                RedirectAttributes redirect) {
        EstadoPedido destino = parsear(estado);
        if (destino == null) {
            redirect.addFlashAttribute("error", "Estado inválido: " + estado);
            return "redirect:/admin/pedidos/" + id;
        }
        try {
            Pedido actualizado = pedidos.cambiarEstado(id, destino);
            redirect.addFlashAttribute("ok", "Pedido " + actualizado.getCodigo() + " actualizado");
        } catch (TransicionEstadoInvalidaException e) {
            redirect.addFlashAttribute("error", "Ese cambio de estado no está permitido. Recarga y revisa el estado actual.");
        } catch (PedidoNoEncontradoException e) {
            throw new RecursoNoEncontradoWeb("El pedido no existe");
        }
        return "redirect:/admin/pedidos/" + id;
    }

    private Pedido buscar(Long id) {
        try {
            return pedidos.porId(id);
        } catch (PedidoNoEncontradoException e) {
            throw new RecursoNoEncontradoWeb("El pedido no existe");
        }
    }

    private EstadoPedido parsear(String estado) {
        if (estado == null || estado.isBlank()) return null;
        try {
            return EstadoPedido.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
