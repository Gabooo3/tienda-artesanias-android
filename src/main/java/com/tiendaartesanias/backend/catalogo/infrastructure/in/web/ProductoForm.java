package com.tiendaartesanias.backend.catalogo.infrastructure.in.web;

import com.tiendaartesanias.backend.catalogo.domain.Producto;

import java.math.BigDecimal;

public class ProductoForm {

    private Long id;
    private String nombre;
    private String descripcion;
    private String materiales;
    private BigDecimal precio;
    private Integer stock = 1;
    private Long categoriaId;
    private String imagenUrl;
    private boolean activo = true;

    public static ProductoForm desde(Producto p) {
        ProductoForm f = new ProductoForm();
        f.id = p.getId();
        f.nombre = p.getNombre();
        f.descripcion = p.getDescripcion();
        f.materiales = p.getMateriales();
        f.precio = p.getPrecio();
        f.stock = p.getStock();
        f.categoriaId = p.getCategoriaId();
        f.imagenUrl = p.getImagenUrl();
        f.activo = p.isActivo();
        return f;
    }

    public static String vacioANull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getMateriales() { return materiales; }
    public void setMateriales(String materiales) { this.materiales = materiales; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
