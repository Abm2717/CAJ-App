package com.caj_app.retiros.dominio.regla;

/**
 * Condición que un retiro debe cumplir antes de aplicar cualquier cargo.
 */
public interface ReglaRetiro {

	/**
	 * Comprueba que el retiro cumpla la regla.
	 *
	 * @param contexto datos del retiro y de la cuenta
	 * @throws com.caj_app.retiros.dominio.RetiroRechazado si el retiro no cumple la regla
	 */
	void validar(ContextoRetiro contexto);
}
