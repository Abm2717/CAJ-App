package com.caj_app.retiros.dominio.regla;

import java.math.BigDecimal;

import com.caj_app.retiros.dominio.MotivoRechazo;
import com.caj_app.retiros.dominio.RetiroRechazado;

/**
 * Lo retirado hoy más el monto solicitado no puede pasar del límite diario.
 */
public class LimiteDiario implements ReglaRetiro {

	private final BigDecimal limite;

	/**
	 * Crea la regla.
	 *
	 * @param limite máximo que se puede retirar en un día, sin comisiones
	 */
	public LimiteDiario(BigDecimal limite) {
		this.limite = limite;
	}

	/**
	 * Rechaza el retiro si supera el límite diario. Llegar exactamente al límite se permite.
	 *
	 * @param contexto datos del retiro y de la cuenta
	 * @throws RetiroRechazado con motivo {@link MotivoRechazo#LIMITE_DIARIO}
	 */
	@Override
	public void validar(ContextoRetiro contexto) {
		if (contexto.retiradoHoy().add(contexto.monto()).compareTo(limite) > 0) {
			throw new RetiroRechazado(MotivoRechazo.LIMITE_DIARIO);
		}
	}
}
