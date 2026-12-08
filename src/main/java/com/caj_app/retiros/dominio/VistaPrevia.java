package com.caj_app.retiros.dominio;

import java.math.BigDecimal;

/**
 * Lo que pasaría con la cuenta si se hiciera un retiro. Es solo informativa: no mueve
 * dinero ni reserva nada.
 *
 * @param monto efectivo solicitado, sin comisión
 * @param comision desglose de la comisión que se cobraría
 * @param saldoActual saldo de la cuenta al consultarla
 * @param saldoResultante saldo que quedaría después de cargar el monto y la comisión total
 */
public record VistaPrevia(BigDecimal monto, Comision comision, BigDecimal saldoActual, BigDecimal saldoResultante) {

	private static final int DECIMALES_MONEDA = 2;

	/**
	 * Arma la vista previa y calcula el saldo resultante. Los importes quedan con dos
	 * decimales y no se redondea.
	 *
	 * @param monto efectivo solicitado, sin comisión
	 * @param comision desglose de la comisión del retiro
	 * @param saldoActual saldo actual de la cuenta
	 * @return la vista previa del retiro
	 * @throws ArithmeticException si el monto o el saldo tienen más de dos decimales
	 *         distintos de cero
	 */
	public static VistaPrevia calcular(BigDecimal monto, Comision comision, BigDecimal saldoActual) {
		BigDecimal montoMonetario = monto.setScale(DECIMALES_MONEDA);
		BigDecimal saldoMonetario = saldoActual.setScale(DECIMALES_MONEDA);
		BigDecimal saldoResultante = saldoMonetario.subtract(montoMonetario).subtract(comision.total());
		return new VistaPrevia(montoMonetario, comision, saldoMonetario, saldoResultante);
	}
}
