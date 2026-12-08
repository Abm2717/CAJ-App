package com.caj_app.retiros.dominio;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Comprobante de un retiro completado.
 *
 * @param retiroId identificador del retiro
 * @param folio folio del recibo
 * @param cuentaEnmascarada número de cuenta, ya enmascarado
 * @param nombreTitular nombre del titular de la cuenta
 * @param montoRetirado efectivo entregado
 * @param comisionCobrada comisión cobrada por el retiro
 * @param emitidoEn momento en que se emitió el recibo
 */
public record Recibo(UUID retiroId, String folio, String cuentaEnmascarada, String nombreTitular,
		BigDecimal montoRetirado, BigDecimal comisionCobrada, Instant emitidoEn) {
}
