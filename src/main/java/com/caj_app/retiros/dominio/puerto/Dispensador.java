package com.caj_app.retiros.dominio.puerto;

import java.math.BigDecimal;
import java.util.UUID;

/** Puerto hacia el dispensador de efectivo. */
public interface Dispensador {

	/**
	 * Ordena la entrega física de efectivo.
	 *
	 * @param operacionId identificador de la operación, igual al del retiro
	 * @param monto efectivo a entregar
	 * @return lo que ocurrió con la entrega
	 */
	ResultadoDispensacion dispensar(UUID operacionId, BigDecimal monto);
}
