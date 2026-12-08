package com.caj_app.retiros.infraestructura.persistencia;

import java.util.concurrent.atomic.AtomicLong;

import com.caj_app.retiros.dominio.puerto.GeneradorFolio;

/** Genera folios consecutivos en memoria ("R-000001"); se reinician al arrancar la aplicación. */
public class GeneradorFolioSecuencial implements GeneradorFolio {

	private final AtomicLong contador = new AtomicLong();

	/**
	 * Devuelve el siguiente folio.
	 *
	 * @return folio con el formato {@code R-000001}
	 */
	@Override
	public String siguiente() {
		return String.format("R-%06d", contador.incrementAndGet());
	}
}
