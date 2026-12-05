package com.itson.ecommerce.api.model;

/**
 * Representa los posibles estados de una orden de compra.
 */
public enum EstadoOrden {
    PENDIENTE,
    PROCESANDO,
    ENVIADO,
    ENTREGADO,
    LISTO_PARA_DESCARGAR,
    CANCELADO
}