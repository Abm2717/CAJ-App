package com.caj_app.retiros.dominio.regla;

import com.caj_app.retiros.dominio.MotivoRechazo;
import com.caj_app.retiros.dominio.RetiroRechazado;

/**
 * El saldo debe cubrir el monto solicitado más la comisión total.
 */
public class SaldoConComision implements ReglaRetiro {

	/**
	 * Rechaza el retiro si el saldo no alcanza. Un saldo exactamente igual al monto más la
	 * comisión se permite.
	 *
	 * @param contexto datos del retiro y de la cuenta
	 * @throws RetiroRechazado con motivo {@link MotivoRechazo#SALDO_INSUFICIENTE}
	 */
	@Override
	public void validar(ContextoRetiro contexto) {
		if (contexto.saldo().compareTo(contexto.monto().add(contexto.comisionTotal())) < 0) {
			throw new RetiroRechazado(MotivoRechazo.SALDO_INSUFICIENTE);
		}
	}
}
