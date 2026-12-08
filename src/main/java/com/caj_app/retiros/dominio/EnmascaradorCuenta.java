package com.caj_app.retiros.dominio;

/**
 * Enmascara números de cuenta para mostrarlos en el recibo.
 */
public final class EnmascaradorCuenta {

	private EnmascaradorCuenta() {
	}

	/**
	 * Antepone cuatro asteriscos a los últimos cuatro dígitos de la cuenta. No valida ni
	 * recorta el valor recibido.
	 *
	 * @param ultimos4 últimos cuatro dígitos de la cuenta
	 * @return la cuenta enmascarada, por ejemplo {@code ****1234}
	 */
	public static String enmascarar(String ultimos4) {
		return "****" + ultimos4;
	}
}
