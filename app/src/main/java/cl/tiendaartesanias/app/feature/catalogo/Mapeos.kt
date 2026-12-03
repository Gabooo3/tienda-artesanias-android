package cl.tiendaartesanias.app.feature.catalogo

import cl.tiendaartesanias.app.core.database.entity.ProductoCacheEntity
import cl.tiendaartesanias.app.core.network.dto.ProductoDto

fun ProductoCacheEntity.aDto() = ProductoDto(
    id = id,
    nombre = nombre,
    descripcion = descripcion,
    materiales = materiales,
    precio = precio,
    stock = stock,
    categoriaId = categoriaId,
    categoriaNombre = categoriaNombre,
    imagenUrl = imagenUrl,
    activo = true,
    creadoEn = null
)
