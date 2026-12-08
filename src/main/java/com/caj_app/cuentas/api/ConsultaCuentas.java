package com.caj_app.cuentas.api;

import java.util.UUID;

/**
 * Lectura de cuentas sin bloqueo.
 */
public interface ConsultaCuentas {

	/**
	 * Obtiene el resumen actual de una cuenta.
	 *
	 * @param cuentaId identificador de la cuenta
	 * @return el resumen de la cuenta
	 * @throws CuentaNoEncontrada si la cuenta no existe
	 */
	ResumenCuenta consultar(UUID cuentaId);
}
