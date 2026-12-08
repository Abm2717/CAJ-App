package com.caj_app.retiros.infraestructura.persistencia;

import com.caj_app.retiros.dominio.puerto.GeneradorFolio;

/** Sustituto temporal del generador de folios hasta que exista la persistencia. */
public class GeneradorFolioPendiente implements GeneradorFolio {

	/**
	 * Aún no está implementado.
	 *
	 * @return nunca devuelve
	 * @throws UnsupportedOperationException siempre
	 */
	@Override
	public String siguiente() {
		throw new UnsupportedOperationException("pendiente: persistencia");
	}
}
