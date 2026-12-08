package com.caj_app.cuentas.api;

import java.math.BigDecimal;
import java.util.UUID;

/** Cargo y reverso sobre una cuenta. El bloqueo de la cuenta se agregará cuando una prueba lo pida. */
public interface OperacionesCuenta {

	/**
	 * Descuenta un importe de la cuenta.
	 *
	 * @param cuentaId identificador de la cuenta
	 * @param operacionId identificador de la operación que origina el cargo
	 * @param concepto razón del cargo
	 * @param monto importe a descontar
	 */
	void cargar(UUID cuentaId, UUID operacionId, Concepto concepto, BigDecimal monto);

	/**
	 * Devuelve a la cuenta un importe cargado antes por la misma operación.
	 *
	 * @param cuentaId identificador de la cuenta
	 * @param operacionId identificador de la operación que originó el cargo
	 * @param concepto razón del cargo que se revierte
	 * @param monto importe a devolver
	 */
	void abonarReverso(UUID cuentaId, UUID operacionId, Concepto concepto, BigDecimal monto);
}
