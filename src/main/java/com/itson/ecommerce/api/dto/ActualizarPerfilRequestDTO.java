package com.itson.ecommerce.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Datos que el cliente autenticado puede modificar de su perfil.
 *
 * El correo y el rol no se incluyen: el correo identifica la cuenta
 * y el rol solo lo administra el servidor.
 */
public record ActualizarPerfilRequestDTO(

        @NotBlank(message = "El nombre es obligatorio.")
        String nombre,

        @NotBlank(message = "El teléfono es obligatorio.")
        @Pattern(
                regexp = "\\d{10}",
                message = "El teléfono debe contener exactamente 10 dígitos."
        )
        String telefono

) {
}
