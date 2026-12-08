package com.caj_app.retiros.dominio.regla;

import java.math.BigDecimal;

/**
 * Datos que necesitan las reglas para evaluar un retiro.
 *
 * @param monto efectivo solicitado, sin comisión
 * @param retiradoHoy total retirado en el día, sin comisiones
 * @param saldo saldo actual de la cuenta
 * @param comisionTotal comisión de este retiro con IVA, ya calculada
 */
public record ContextoRetiro(BigDecimal monto, BigDecimal retiradoHoy, BigDecimal saldo,
		BigDecimal comisionTotal) {
}
