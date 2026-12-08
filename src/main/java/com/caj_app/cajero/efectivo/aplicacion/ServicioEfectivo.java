package com.caj_app.cajero.efectivo.aplicacion;

import java.math.BigDecimal;
import java.util.UUID;

import com.caj_app.cajero.api.EfectivoCajero;

/** Efectivo del cajero. Sus operaciones aún no están implementadas. */
public class ServicioEfectivo implements EfectivoCajero {

	/**
	 * Aún no está implementado.
	 *
	 * @param operacionId identificador de la operación
	 * @param monto efectivo que se aparta
	 * @throws UnsupportedOperationException siempre
	 */
	@Override
	public void reservar(UUID operacionId, BigDecimal monto) {
		throw new UnsupportedOperationException("pendiente: persistencia");
	}

	/**
	 * Aún no está implementado.
	 *
	 * @param operacionId identificador de la operación
	 * @throws UnsupportedOperationException siempre
	 */
	@Override
	public void confirmarEntrega(UUID operacionId) {
		throw new UnsupportedOperationException("pendiente: persistencia");
	}

	/**
	 * Aún no está implementado.
	 *
	 * @param operacionId identificador de la operación
	 * @throws UnsupportedOperationException siempre
	 */
	@Override
	public void liberar(UUID operacionId) {
		throw new UnsupportedOperationException("pendiente: persistencia");
	}
}
