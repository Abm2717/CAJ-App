package com.caj_app.cuentas.aplicacion;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

import com.caj_app.cuentas.api.Concepto;
import com.caj_app.cuentas.api.ConsultaCuentas;
import com.caj_app.cuentas.api.CuentaNoEncontrada;
import com.caj_app.cuentas.api.OperacionesCuenta;
import com.caj_app.cuentas.api.ResumenCuenta;
import com.caj_app.cuentas.dominio.EstadoCuenta;
import com.caj_app.cuentas.dominio.TipoMovimiento;
import com.caj_app.cuentas.infraestructura.persistencia.CuentaEntidad;
import com.caj_app.cuentas.infraestructura.persistencia.CuentaJpaRepositorio;
import com.caj_app.cuentas.infraestructura.persistencia.MovimientoCuentaJpaRepositorio;

/**
 * Consulta de cuentas. Las operaciones de {@link OperacionesCuenta} aún no están implementadas.
 */
public class ServicioCuentas implements ConsultaCuentas, OperacionesCuenta {

	private final CuentaJpaRepositorio cuentas;
	private final MovimientoCuentaJpaRepositorio movimientos;
	private final Clock reloj;

	/**
	 * Crea el servicio.
	 *
	 * @param cuentas repositorio de cuentas
	 * @param movimientos repositorio de movimientos
	 * @param reloj reloj que determina la fecha de hoy
	 */
	public ServicioCuentas(CuentaJpaRepositorio cuentas, MovimientoCuentaJpaRepositorio movimientos, Clock reloj) {
		this.cuentas = cuentas;
		this.movimientos = movimientos;
		this.reloj = reloj;
	}

	/**
	 * Obtiene el resumen de una cuenta. Lo retirado hoy son los cargos por retiro menos los
	 * reversos de retiro con fecha contable de hoy. El nombre del titular y los últimos cuatro
	 * dígitos aún no se consultan y van en {@code null}.
	 *
	 * @param cuentaId identificador de la cuenta
	 * @return el resumen de la cuenta
	 * @throws CuentaNoEncontrada si la cuenta no existe
	 */
	@Override
	public ResumenCuenta consultar(UUID cuentaId) {
		CuentaEntidad cuenta = cuentas.findById(cuentaId).orElseThrow(() -> new CuentaNoEncontrada(cuentaId));
		LocalDate hoy = LocalDate.now(reloj);
		BigDecimal retiradoHoy = movimientos.sumarMontos(cuentaId, TipoMovimiento.CARGO_RETIRO, hoy)
				.subtract(movimientos.sumarMontos(cuentaId, TipoMovimiento.ABONO_REVERSO_RETIRO, hoy));
		return new ResumenCuenta(cuentaId, cuenta.getEstado() == EstadoCuenta.ACTIVA, cuenta.getSaldo(), retiradoHoy,
				null, // nombreTitular: pendiente
				null); // ultimos4: pendiente
	}

	/**
	 * Aún no está implementado.
	 *
	 * @param cuentaId identificador de la cuenta
	 * @param operacionId identificador de la operación que origina el cargo
	 * @param concepto razón del cargo
	 * @param monto importe a descontar
	 * @throws UnsupportedOperationException siempre
	 */
	@Override
	public void cargar(UUID cuentaId, UUID operacionId, Concepto concepto, BigDecimal monto) {
		throw new UnsupportedOperationException("pendiente: persistencia");
	}

	/**
	 * Aún no está implementado.
	 *
	 * @param cuentaId identificador de la cuenta
	 * @param operacionId identificador de la operación que originó el cargo
	 * @param concepto razón del cargo que se revierte
	 * @param monto importe a devolver
	 * @throws UnsupportedOperationException siempre
	 */
	@Override
	public void abonarReverso(UUID cuentaId, UUID operacionId, Concepto concepto, BigDecimal monto) {
		throw new UnsupportedOperationException("pendiente: persistencia");
	}
}
