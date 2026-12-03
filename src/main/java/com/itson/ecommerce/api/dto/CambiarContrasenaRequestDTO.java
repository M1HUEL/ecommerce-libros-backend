package com.itson.ecommerce.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos necesarios para cambiar la contraseña del cliente autenticado.
 */
public record CambiarContrasenaRequestDTO(

        @NotBlank(message = "La contraseña actual es obligatoria.")
        String contrasenaActual,

        @NotBlank(message = "La nueva contraseña es obligatoria.")
        @Size(
                min = 8,
                message = "La nueva contraseña debe tener al menos 8 caracteres."
        )
        String contrasenaNueva

) {
}
