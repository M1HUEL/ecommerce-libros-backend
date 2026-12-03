package com.itson.ecommerce.api.controller;

import com.itson.ecommerce.api.dto.ActualizarPerfilRequestDTO;
import com.itson.ecommerce.api.dto.CambiarContrasenaRequestDTO;
import com.itson.ecommerce.api.dto.PerfilResponseDTO;
import com.itson.ecommerce.api.model.Usuario;
import com.itson.ecommerce.api.service.PerfilService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST del perfil del cliente autenticado.
 *
 * La identidad se obtiene exclusivamente del JWT mediante
 * {@code Authentication#getName()}, por lo que cada cliente solo
 * puede consultar y modificar su propia cuenta.
 *
 * Todas las solicitudes requieren un token Bearer válido.
 */
@RestController
@RequestMapping("/api/perfil")
public class PerfilController {

    private final PerfilService perfilService;

    public PerfilController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    /**
     * Consulta el perfil del cliente autenticado.
     *
     * GET /api/perfil
     */
    @GetMapping
    public ResponseEntity<PerfilResponseDTO> consultar(
            Authentication authentication) {

        Usuario usuario = perfilService.obtener(authentication.getName());

        return ResponseEntity.ok(PerfilResponseDTO.desde(usuario));
    }

    /**
     * Actualiza el nombre y el teléfono del cliente autenticado.
     *
     * PUT /api/perfil
     */
    @PutMapping
    public ResponseEntity<PerfilResponseDTO> actualizar(
            Authentication authentication,
            @Valid @RequestBody ActualizarPerfilRequestDTO solicitud) {

        Usuario usuario = perfilService.actualizar(
                authentication.getName(),
                solicitud
        );

        return ResponseEntity.ok(PerfilResponseDTO.desde(usuario));
    }

    /**
     * Cambia la contraseña del cliente autenticado.
     *
     * PUT /api/perfil/contrasena
     */
    @PutMapping("/contrasena")
    public ResponseEntity<Void> cambiarContrasena(
            Authentication authentication,
            @Valid @RequestBody CambiarContrasenaRequestDTO solicitud) {

        perfilService.cambiarContrasena(
                authentication.getName(),
                solicitud
        );

        return ResponseEntity.noContent().build();
    }
}
