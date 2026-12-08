package com.caj_app.retiros.dominio.regla;

import java.math.BigDecimal;

import com.caj_app.retiros.dominio.MotivoRechazo;
import com.caj_app.retiros.dominio.RetiroRechazado;

/**
 * El monto solicitado debe ser múltiplo de 200.
 */
public class MultiploDe200 implements ReglaRetiro {

	private static final BigDecimal MULTIPLO = new BigDecimal("200");

	/**
	 * Crea la regla.
	 */
	public MultiploDe200() {
	}

	/**
	 * Rechaza el retiro si el monto, sin comisión, no es múltiplo de 200.
	 *
	 * @param contexto datos del retiro y de la cuenta
	 * @throws RetiroRechazado con motivo {@link MotivoRechazo#MONTO_NO_MULTIPLO_DE_200}
	 */
	@Override
	public void validar(ContextoRetiro contexto) {
		if (contexto.monto().remainder(MULTIPLO).signum() != 0) {
			throw new RetiroRechazado(MotivoRechazo.MONTO_NO_MULTIPLO_DE_200);
		}
	}
}
