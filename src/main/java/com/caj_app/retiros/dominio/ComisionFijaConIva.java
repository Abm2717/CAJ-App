package com.caj_app.retiros.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Comisión de importe fijo más el IVA sobre ese importe. No depende del monto retirado.
 */
public class ComisionFijaConIva implements PoliticaComision {

	private static final int DECIMALES_MONEDA = 2;

	private final BigDecimal comisionBase;
	private final BigDecimal tasaIva;

	/**
	 * Crea la política de comisión.
	 *
	 * @param comisionBase importe fijo de la comisión, sin IVA
	 * @param tasaIva tasa de IVA como fracción, por ejemplo {@code 0.16}
	 */
	public ComisionFijaConIva(BigDecimal comisionBase, BigDecimal tasaIva) {
		this.comisionBase = comisionBase;
		this.tasaIva = tasaIva;
	}

	/**
	 * Calcula la comisión. La base y el IVA quedan con dos decimales; si sobran decimales
	 * se redondea hacia arriba.
	 *
	 * @param montoRetirado monto del retiro; no influye en el resultado
	 * @return el desglose de la comisión
	 */
	@Override
	public Comision calcular(BigDecimal montoRetirado) {
		BigDecimal base = aEscalaMonetaria(comisionBase);
		BigDecimal iva = aEscalaMonetaria(comisionBase.multiply(tasaIva));
		BigDecimal total = base.add(iva);
		return new Comision(base, iva, total);
	}

	/** Si sobran decimales, redondea hacia arriba. */
	private static BigDecimal aEscalaMonetaria(BigDecimal importe) {
		return importe.setScale(DECIMALES_MONEDA, RoundingMode.CEILING);
	}
}
