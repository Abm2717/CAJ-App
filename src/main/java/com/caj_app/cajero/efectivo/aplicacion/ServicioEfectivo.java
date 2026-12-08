package com.caj_app.cajero.efectivo.aplicacion;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import com.caj_app.cajero.api.EfectivoCajero;
import com.caj_app.cajero.efectivo.dominio.EstadoReserva;
import com.caj_app.cajero.efectivo.infraestructura.CajeroEntidad;
import com.caj_app.cajero.efectivo.infraestructura.CajeroJpaRepositorio;
import com.caj_app.cajero.efectivo.infraestructura.InventarioBilleteEntidad;
import com.caj_app.cajero.efectivo.infraestructura.InventarioBilleteId;
import com.caj_app.cajero.efectivo.infraestructura.InventarioBilleteJpaRepositorio;
import com.caj_app.cajero.efectivo.infraestructura.ReservaEfectivoEntidad;
import com.caj_app.cajero.efectivo.infraestructura.ReservaEfectivoJpaRepositorio;

import org.springframework.transaction.annotation.Transactional;

/**
 * Efectivo del cajero: aparta billetes para un retiro, confirma su entrega o los libera.
 * Usa el único cajero registrado. Los billetes de 500 solo salen en pares.
 */
public class ServicioEfectivo implements EfectivoCajero {

	private static final int B200 = 200;
	private static final int B500 = 500;

	private final CajeroJpaRepositorio cajeros;
	private final InventarioBilleteJpaRepositorio inventario;
	private final ReservaEfectivoJpaRepositorio reservas;
	private final Clock reloj;

	/**
	 * Crea el servicio.
	 *
	 * @param cajeros repositorio de cajeros
	 * @param inventario repositorio del inventario de billetes
	 * @param reservas repositorio de reservas de efectivo
	 * @param reloj reloj para las marcas de tiempo
	 */
	public ServicioEfectivo(CajeroJpaRepositorio cajeros, InventarioBilleteJpaRepositorio inventario,
			ReservaEfectivoJpaRepositorio reservas, Clock reloj) {
		this.cajeros = cajeros;
		this.inventario = inventario;
		this.reservas = reservas;
		this.reloj = reloj;
	}

	/**
	 * Aparta los billetes de un monto: pasan de disponibles a reservados.
	 *
	 * @param operacionId identificador de la operación
	 * @param monto efectivo que se aparta; múltiplo de 200
	 * @throws IllegalStateException si no hay cajero o no alcanzan los billetes
	 */
	@Override
	@Transactional
	public void reservar(UUID operacionId, BigDecimal monto) {
		UUID cajeroId = cajero().getId();
		int total = monto.intValueExact();
		if (total <= 0 || total % B200 != 0) {
			throw new IllegalStateException("Monto no entregable: " + monto);
		}
		InventarioBilleteEntidad inv200 = existencia(cajeroId, B200);
		InventarioBilleteEntidad inv500 = existencia(cajeroId, B500);
		// Preferimos pares de 500 (1000) mientras haya; el resto en billetes de 200.
		int pares = Math.min(total / 1000, inv500.getDisponibles() / 2);
		int b500 = pares * 2;
		int b200 = (total - b500 * B500) / B200;
		if (b200 > inv200.getDisponibles()) {
			throw new IllegalStateException("El cajero no tiene billetes suficientes");
		}
		inv200.setDisponibles(inv200.getDisponibles() - b200);
		inv200.setReservados(inv200.getReservados() + b200);
		inv500.setDisponibles(inv500.getDisponibles() - b500);
		inv500.setReservados(inv500.getReservados() + b500);
		inventario.save(inv200);
		inventario.save(inv500);
		reservas.save(new ReservaEfectivoEntidad(operacionId, cajeroId, b200, b500, EstadoReserva.RESERVADA,
				reloj.instant()));
	}

	/**
	 * Confirma la entrega: los billetes reservados salen del cajero.
	 *
	 * @param operacionId identificador de la operación
	 */
	@Override
	@Transactional
	public void confirmarEntrega(UUID operacionId) {
		ReservaEfectivoEntidad reserva = reserva(operacionId);
		mover(reserva, false);
		cerrar(reserva, EstadoReserva.ENTREGADA);
	}

	/**
	 * Libera la reserva: los billetes reservados vuelven a disponibles.
	 *
	 * @param operacionId identificador de la operación
	 */
	@Override
	@Transactional
	public void liberar(UUID operacionId) {
		ReservaEfectivoEntidad reserva = reserva(operacionId);
		mover(reserva, true);
		cerrar(reserva, EstadoReserva.LIBERADA);
	}

	private void mover(ReservaEfectivoEntidad reserva, boolean devolver) {
		ajustar(reserva.getCajeroId(), B200, reserva.getBilletes200(), devolver);
		ajustar(reserva.getCajeroId(), B500, reserva.getBilletes500(), devolver);
	}

	private void ajustar(UUID cajeroId, int denominacion, int cantidad, boolean devolver) {
		InventarioBilleteEntidad inv = existencia(cajeroId, denominacion);
		inv.setReservados(inv.getReservados() - cantidad);
		if (devolver) {
			inv.setDisponibles(inv.getDisponibles() + cantidad);
		}
		inventario.save(inv);
	}

	private void cerrar(ReservaEfectivoEntidad reserva, EstadoReserva estado) {
		Instant ahora = reloj.instant();
		reserva.setEstado(estado);
		reserva.setActualizadaEn(ahora);
		reservas.save(reserva);
	}

	private ReservaEfectivoEntidad reserva(UUID operacionId) {
		ReservaEfectivoEntidad reserva = reservas.findById(operacionId)
				.orElseThrow(() -> new IllegalStateException("No hay reserva para la operación " + operacionId));
		if (reserva.getEstado() != EstadoReserva.RESERVADA) {
			throw new IllegalStateException("La reserva ya está " + reserva.getEstado());
		}
		return reserva;
	}

	private CajeroEntidad cajero() {
		return cajeros.findAll().stream().findFirst()
				.orElseThrow(() -> new IllegalStateException("No hay cajero registrado"));
	}

	private InventarioBilleteEntidad existencia(UUID cajeroId, int denominacion) {
		return inventario.findById(new InventarioBilleteId(cajeroId, denominacion))
				.orElseThrow(() -> new IllegalStateException("Sin inventario de billetes de " + denominacion));
	}
}
