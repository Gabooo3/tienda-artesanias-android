package com.tiendaartesanias.backend.catalogo.infrastructure.in.web;

import com.tiendaartesanias.backend.catalogo.application.GestionarCategoriasAdmin;
import com.tiendaartesanias.backend.catalogo.application.GestionarProductosAdmin;
import com.tiendaartesanias.backend.catalogo.domain.OrdenProducto;
import com.tiendaartesanias.backend.catalogo.domain.Producto;
import com.tiendaartesanias.backend.catalogo.domain.ProductoBusqueda;
import com.tiendaartesanias.backend.shared.infrastructure.web.RecursoNoEncontradoWeb;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/productos")
public class AdminProductoWebController {

    private static final int TAMANO = 20;

    private final GestionarProductosAdmin productos;
    private final GestionarCategoriasAdmin categorias;

    public AdminProductoWebController(GestionarProductosAdmin productos, GestionarCategoriasAdmin categorias) {
        this.productos = productos;
        this.categorias = categorias;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q,
                         @RequestParam(required = false) Long categoria,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {
        ProductoBusqueda busqueda = new ProductoBusqueda(q, categoria, OrdenProducto.RECIENTES, page, TAMANO);
        model.addAttribute("productos", productos.listar(busqueda));
        model.addAttribute("categorias", categorias.listar());
        model.addAttribute("q", q);
        model.addAttribute("categoriaActual", categoria);
        return "admin/productos";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        return formulario(model, new ProductoForm(), null);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        return formulario(model, ProductoForm.desde(buscar(id)), null);
    }

    @PostMapping
    public String crear(@ModelAttribute("form") ProductoForm form, BindingResult binding,
                        Model model, RedirectAttributes redirect) {
        String error = validar(form, binding);
        if (error != null) return formulario(model, form, error);
        try {
            Producto creado = productos.crear(
                form.getNombre(), ProductoForm.vacioANull(form.getDescripcion()), ProductoForm.vacioANull(form.getMateriales()),
                form.getPrecio(), form.getStock(), form.getCategoriaId(), ProductoForm.vacioANull(form.getImagenUrl())
            );
            redirect.addFlashAttribute("ok", "Producto \"" + creado.getNombre() + "\" creado");
            return "redirect:/admin/productos";
        } catch (IllegalArgumentException | DataAccessException e) {
            return formulario(model, form, mensaje(e));
        }
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @ModelAttribute("form") ProductoForm form, BindingResult binding,
                             Model model, RedirectAttributes redirect) {
        form.setId(id);
        String error = validar(form, binding);
        if (error != null) return formulario(model, form, error);
        try {
            Producto actualizado = productos.actualizar(
                id, form.getNombre(), ProductoForm.vacioANull(form.getDescripcion()), ProductoForm.vacioANull(form.getMateriales()),
                form.getPrecio(), form.getStock(), form.getCategoriaId(), ProductoForm.vacioANull(form.getImagenUrl()), form.isActivo()
            );
            redirect.addFlashAttribute("ok", "Producto \"" + actualizado.getNombre() + "\" actualizado");
            return "redirect:/admin/productos";
        } catch (IllegalArgumentException | DataAccessException e) {
            return formulario(model, form, mensaje(e));
        }
    }

    @PostMapping("/{id}/activo")
    public String cambiarActivo(@PathVariable Long id, @RequestParam boolean activo, RedirectAttributes redirect) {
        Producto p = buscar(id);
        productos.cambiarActivo(id, activo);
        redirect.addFlashAttribute("ok", "\"" + p.getNombre() + "\" " + (activo ? "visible en la app" : "oculto de la app"));
        return "redirect:/admin/productos";
    }

    private String formulario(Model model, ProductoForm form, String error) {
        model.addAttribute("form", form);
        model.addAttribute("categorias", categorias.listar());
        model.addAttribute("error", error);
        return "admin/producto-form";
    }

    private Producto buscar(Long id) {
        try {
            return productos.porId(id);
        } catch (IllegalArgumentException e) {
            throw new RecursoNoEncontradoWeb("El producto no existe");
        }
    }

    private String validar(ProductoForm form, BindingResult binding) {
        if (binding.hasFieldErrors("precio")) return "El precio debe ser un número, sin puntos ni signo $";
        if (binding.hasFieldErrors("stock")) return "El stock debe ser un número entero";
        if (binding.hasErrors()) return "Revisa los datos del formulario";
        if (form.getStock() == null) return "Stock obligatorio";
        return null;
    }

    private String mensaje(RuntimeException e) {
        if (e instanceof DataIntegrityViolationException) return "Los datos no cumplen las reglas de la base de datos";
        if (e instanceof DataAccessException) return "La categoría elegida no existe";
        return e.getMessage();
    }
}
