package com.caj_app.retiros.aplicacion;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Datos con los que se pide un retiro.
 *
 * @param cuentaId identificador de la cuenta de la que se retira
 * @param monto efectivo solicitado, sin comisión
 */
public record SolicitudRetiro(UUID cuentaId, BigDecimal monto) {
}
