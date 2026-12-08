package com.caj_app.cajero.api;

/**
 * Bitácora de auditoría: solo permite registrar.
 */
public interface Bitacora {

	/**
	 * Agrega un evento a la bitácora.
	 *
	 * @param evento evento que se registra
	 */
	void registrar(EventoBitacora evento);
}
