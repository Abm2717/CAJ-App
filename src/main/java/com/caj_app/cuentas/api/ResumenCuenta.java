package com.caj_app.cuentas.api;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Estado de una cuenta en el momento de consultarla.
 *
 * @param cuentaId identificador de la cuenta
 * @param activa {@code true} si la cuenta está activa
 * @param saldo saldo actual
 * @param retiradoHoy total retirado en el día, descontando los reversos y sin comisiones
 * @param nombreTitular nombre del titular de la cuenta
 * @param ultimos4 últimos cuatro dígitos del número de cuenta
 */
public record ResumenCuenta(UUID cuentaId, boolean activa, BigDecimal saldo, BigDecimal retiradoHoy,
		String nombreTitular, String ultimos4) {
}
