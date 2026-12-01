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

	public ComisionFijaConIva(BigDecimal comisionBase, BigDecimal tasaIva) {
		this.comisionBase = comisionBase;
		this.tasaIva = tasaIva;
	}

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
