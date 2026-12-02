
package com.itson.ecommerce.api.dto;

import com.itson.ecommerce.api.model.MetodoPago;

/**
 * Datos recibidos al confirmar una compra.
 *
 * El correo del cliente se obtiene de Spring Security,
 * no del cuerpo de la solicitud.
 *
 * Toda compra requiere una dirección registrada y seleccionada,
 * independientemente de si contiene libros físicos o digitales.
 *
 * metodoPago identifica el método seleccionado
 * por el cliente. No implica procesar un cobro real.
 */
public record CheckoutRequestDTO(
        Long direccionId,
        MetodoPago metodoPago
) {
}
