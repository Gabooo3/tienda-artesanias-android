package com.tiendaartesanias.backend.catalogo.infrastructure.in.web;

import com.tiendaartesanias.backend.catalogo.application.GestionarCategoriasAdmin;
import com.tiendaartesanias.backend.catalogo.domain.Categoria;
import com.tiendaartesanias.backend.catalogo.domain.SlugInvalidoException;
import com.tiendaartesanias.backend.shared.infrastructure.web.RecursoNoEncontradoWeb;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categorias")
public class AdminCategoriaWebController {

    private final GestionarCategoriasAdmin categorias;

    public AdminCategoriaWebController(GestionarCategoriasAdmin categorias) {
        this.categorias = categorias;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias", categorias.listar());
        return "admin/categorias";
    }

    @PostMapping
    public String crear(@RequestParam String nombre,
                        @RequestParam(required = false) String imagenUrl,
                        RedirectAttributes redirect) {
        try {
            Categoria nueva = categorias.crear(nombre, vacioANull(imagenUrl));
            redirect.addFlashAttribute("ok", "Categoría \"" + nueva.getNombre() + "\" creada");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (SlugInvalidoException e) {
            redirect.addFlashAttribute("error", "Ya existe una categoría con ese nombre");
        }
        return "redirect:/admin/categorias";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("categoria", buscar(id));
        return "admin/categoria-form";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @RequestParam String nombre,
                             @RequestParam(required = false) String imagenUrl,
                             @RequestParam(defaultValue = "false") boolean activa,
                             RedirectAttributes redirect) {
        buscar(id);
        try {
            Categoria actualizada = categorias.actualizar(id, nombre, vacioANull(imagenUrl), activa);
            redirect.addFlashAttribute("ok", "Categoría \"" + actualizada.getNombre() + "\" actualizada");
            return "redirect:/admin/categorias";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (SlugInvalidoException e) {
            redirect.addFlashAttribute("error", "Ya existe una categoría con ese nombre");
        }
        return "redirect:/admin/categorias/" + id + "/editar";
    }

    @PostMapping("/{id}/activa")
    public String cambiarActiva(@PathVariable Long id, @RequestParam boolean activa, RedirectAttributes redirect) {
        Categoria c = buscar(id);
        categorias.cambiarActiva(id, activa);
        redirect.addFlashAttribute("ok", "\"" + c.getNombre() + "\" " + (activa ? "activada" : "desactivada"));
        return "redirect:/admin/categorias";
    }

    private Categoria buscar(Long id) {
        return categorias.listar().stream()
            .filter(c -> c.getId().equals(id))
            .findFirst()
            .orElseThrow(() -> new RecursoNoEncontradoWeb("La categoría no existe"));
    }

    private String vacioANull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
