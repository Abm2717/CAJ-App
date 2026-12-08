package com.caj_app.cajero.api;

import java.math.BigDecimal;
import java.util.UUID;

/** Reserva, entrega y liberación del efectivo del cajero. */
public interface EfectivoCajero {

	/**
	 * Aparta el efectivo de una operación antes de entregarlo.
	 *
	 * @param operacionId identificador de la operación
	 * @param monto efectivo que se aparta
	 */
	void reservar(UUID operacionId, BigDecimal monto);

	/**
	 * Da por entregado el efectivo reservado de una operación.
	 *
	 * @param operacionId identificador de la operación
	 */
	void confirmarEntrega(UUID operacionId);

	/**
	 * Regresa a disponibles el efectivo reservado de una operación que no se entregó.
	 *
	 * @param operacionId identificador de la operación
	 */
	void liberar(UUID operacionId);
}
