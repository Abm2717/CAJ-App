package com.caj_app.cuentas.api;

import java.util.UUID;

/**
 * No existe una cuenta con el identificador solicitado.
 */
public class CuentaNoEncontrada extends RuntimeException {

	/**
	 * Crea la excepción.
	 *
	 * @param cuentaId identificador que no se encontró
	 */
	public CuentaNoEncontrada(UUID cuentaId) {
		super("Cuenta no encontrada: " + cuentaId);
	}
}
