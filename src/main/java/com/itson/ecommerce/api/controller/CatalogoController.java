package com.itson.ecommerce.api.controller;

import com.itson.ecommerce.api.dto.CatalogoPublicoDTO;
import com.itson.ecommerce.api.service.LibroService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * API REST del catálogo público con filtros completos.
 *
 * A diferencia de {@code /api/libros}, esta ruta devuelve también
 * las opciones disponibles de categorías y autores, además de
 * aplicar búsqueda, categoría, autor y ordenamiento.
 */
@RestController
@RequestMapping("/api/catalogo")
public class CatalogoController {

    private final LibroService libroService;

    public CatalogoController(LibroService libroService) {
        this.libroService = libroService;
    }

    /**
     * GET /api/catalogo?q=&categoria=&autor=&orden=&precioMin=&precioMax=
     *
     * El parámetro {@code busqueda} se acepta también por
     * compatibilidad con el controlador MVC existente.
     *
     * Los precios son opcionales y se comparan contra el precio
     * mínimo disponible de cada libro.
     */
    @GetMapping
    public CatalogoPublicoDTO consultar(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "busqueda", required = false)
            String busqueda,
            @RequestParam(name = "categoria", required = false)
            String categoria,
            @RequestParam(name = "autor", required = false)
            String autor,
            @RequestParam(name = "orden", defaultValue = "relevancia")
            String orden,
            @RequestParam(name = "precioMin", required = false)
            BigDecimal precioMin,
            @RequestParam(name = "precioMax", required = false)
            BigDecimal precioMax) {

        String termino = (q != null && !q.isBlank()) ? q : busqueda;

        return libroService.consultarCatalogoPublico(
                termino,
                categoria,
                autor,
                orden,
                precioMin,
                precioMax
        );
    }
}
