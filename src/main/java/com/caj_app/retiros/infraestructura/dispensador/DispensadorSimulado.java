package com.caj_app.retiros.infraestructura.dispensador;

import java.math.BigDecimal;
import java.util.UUID;

import com.caj_app.retiros.dominio.puerto.Dispensador;
import com.caj_app.retiros.dominio.puerto.ResultadoDispensacion;

/** Dispensador de mentira: siempre entrega el efectivo completo. */
public class DispensadorSimulado implements Dispensador {

	/**
	 * Simula la entrega del efectivo.
	 *
	 * @param operacionId identificador de la operación
	 * @param monto efectivo a entregar
	 * @return siempre {@link ResultadoDispensacion#EXITO}
	 */
	@Override
	public ResultadoDispensacion dispensar(UUID operacionId, BigDecimal monto) {
		return ResultadoDispensacion.EXITO;
	}
}
