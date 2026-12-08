package com.caj_app.retiros.infraestructura.dispensador;

import java.math.BigDecimal;
import java.util.UUID;

import com.caj_app.retiros.dominio.puerto.Dispensador;
import com.caj_app.retiros.dominio.puerto.ResultadoDispensacion;

/** Dispensador de mentira. Sus operaciones aún no están implementadas. */
public class DispensadorSimulado implements Dispensador {

	/**
	 * Aún no está implementado.
	 *
	 * @param operacionId identificador de la operación
	 * @param monto efectivo a entregar
	 * @return nunca devuelve
	 * @throws UnsupportedOperationException siempre
	 */
	@Override
	public ResultadoDispensacion dispensar(UUID operacionId, BigDecimal monto) {
		throw new UnsupportedOperationException("pendiente: persistencia");
	}
}
