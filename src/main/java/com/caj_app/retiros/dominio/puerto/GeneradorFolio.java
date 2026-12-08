package com.caj_app.retiros.dominio.puerto;

/** Puerto que entrega folios para los recibos. */
public interface GeneradorFolio {

	/**
	 * Entrega un folio nuevo.
	 *
	 * @return el siguiente folio
	 */
	String siguiente();
}
