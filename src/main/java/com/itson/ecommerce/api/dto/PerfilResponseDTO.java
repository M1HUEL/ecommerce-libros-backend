package com.itson.ecommerce.api.dto;

import com.itson.ecommerce.api.model.Usuario;

/**
 * Datos públicos del perfil del cliente autenticado.
 *
 * Nunca expone la contraseña ni su hash BCrypt.
 */
public record PerfilResponseDTO(
        Long id,
        String nombre,
        String correo,
        String telefono,
        String rol
) {

    /** Convierte la entidad en la representación pública de la API. */
    public static PerfilResponseDTO desde(Usuario usuario) {

        return new PerfilResponseDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getTelefono(),
                usuario.getRol() != null ? usuario.getRol().name() : "USER"
        );
    }
}
