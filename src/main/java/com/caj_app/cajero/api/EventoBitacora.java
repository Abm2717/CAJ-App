package com.caj_app.cajero.api;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Suceso que se anota en la bitácora de auditoría.
 *
 * @param tipo clase de evento
 * @param resultado desenlace de la operación
 * @param motivo causa del resultado, por ejemplo el motivo de un rechazo
 * @param monto monto involucrado
 * @param cuentaId identificador de la cuenta involucrada
 */
public record EventoBitacora(TipoEvento tipo, Resultado resultado, String motivo, BigDecimal monto, UUID cuentaId) {
}
