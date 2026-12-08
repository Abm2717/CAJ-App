package com.caj_app.retiros.dominio;

import java.util.UUID;

/**
 * El dispensador no entregó el efectivo y el cargo se revirtió.
 */
public class RetiroNoEntregado extends RuntimeException {

	private final UUID retiroId;

	/**
	 * Crea la excepción.
	 *
	 * @param retiroId identificador del retiro revertido
	 */
	public RetiroNoEntregado(UUID retiroId) {
		super("Retiro no entregado: " + retiroId);
		this.retiroId = retiroId;
	}

	/**
	 * Indica qué retiro no se entregó.
	 *
	 * @return el identificador del retiro
	 */
	public UUID getRetiroId() {
		return retiroId;
	}
}
