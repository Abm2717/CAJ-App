package com.caj_app.retiros.dominio;

import java.math.BigDecimal;

/**
 * Forma de calcular la comisión que se cobra por un retiro.
 */
public interface PoliticaComision {

	/**
	 * Calcula la comisión de un retiro.
	 *
	 * @param monto monto que se va a retirar
	 * @return el desglose de la comisión
	 */
	Comision calcular(BigDecimal monto);
}
