package com.caj_app.retiros.dominio;

import java.math.BigDecimal;

/**
 * Desglose de la comisión de un retiro.
 *
 * @param base importe de la comisión sin IVA
 * @param iva IVA calculado sobre la base
 * @param total suma de la base y el IVA
 */
public record Comision(BigDecimal base, BigDecimal iva, BigDecimal total) {
}
