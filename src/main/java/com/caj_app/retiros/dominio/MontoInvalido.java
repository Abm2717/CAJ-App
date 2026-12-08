package com.caj_app.retiros.dominio;

import java.math.BigDecimal;

/**
 * El monto falta o no es mayor que cero.
 */
public class MontoInvalido extends RuntimeException {

	/**
	 * Crea la excepción.
	 *
	 * @param monto monto recibido; puede ser {@code null}
	 */
	public MontoInvalido(BigDecimal monto) {
		super("El monto debe ser mayor que cero: " + monto);
	}
}
