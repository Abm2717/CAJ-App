package com.caj_app.cuentas.aplicacion;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

import com.caj_app.cuentas.api.Concepto;
import com.caj_app.cuentas.api.ConsultaCuentas;
import com.caj_app.cuentas.api.CuentaNoEncontrada;
import com.caj_app.cuentas.api.OperacionesCuenta;
import com.caj_app.cuentas.api.ResumenCuenta;
import com.caj_app.cuentas.dominio.EstadoCuenta;
import com.caj_app.cuentas.dominio.TipoMovimiento;
import com.caj_app.cuentas.infraestructura.persistencia.ClienteJpaRepositorio;
import com.caj_app.cuentas.infraestructura.persistencia.CuentaEntidad;
import com.caj_app.cuentas.infraestructura.persistencia.CuentaJpaRepositorio;
import com.caj_app.cuentas.infraestructura.persistencia.MovimientoCuentaEntidad;
import com.caj_app.cuentas.infraestructura.persistencia.MovimientoCuentaJpaRepositorio;

import org.springframework.transaction.annotation.Transactional;

/**
 * Consulta de cuentas y cargos o reversos sobre su saldo.
 */
public class ServicioCuentas implements ConsultaCuentas, OperacionesCuenta {

	private final CuentaJpaRepositorio cuentas;
	private final MovimientoCuentaJpaRepositorio movimientos;
	private final ClienteJpaRepositorio clientes;
	private final Clock reloj;

	/**
	 * Crea el servicio sin acceso a los clientes: el resumen no incluye titular ni últimos dígitos.
	 *
	 * @param cuentas repositorio de cuentas
	 * @param movimientos repositorio de movimientos
	 * @param reloj reloj que determina la fecha de hoy
	 */
	public ServicioCuentas(CuentaJpaRepositorio cuentas, MovimientoCuentaJpaRepositorio movimientos, Clock reloj) {
		this(cuentas, movimientos, null, reloj);
	}

	/**
	 * Crea el servicio.
	 *
	 * @param cuentas repositorio de cuentas
	 * @param movimientos repositorio de movimientos
	 * @param clientes repositorio de clientes, de donde sale el nombre del titular
	 * @param reloj reloj que determina la fecha de hoy
	 */
	public ServicioCuentas(CuentaJpaRepositorio cuentas, MovimientoCuentaJpaRepositorio movimientos,
			ClienteJpaRepositorio clientes, Clock reloj) {
		this.cuentas = cuentas;
		this.movimientos = movimientos;
		this.clientes = clientes;
		this.reloj = reloj;
	}

	/**
	 * Obtiene el resumen de una cuenta. Lo retirado hoy son los cargos por retiro menos los
	 * reversos de retiro con fecha contable de hoy. El titular y los últimos cuatro dígitos
	 * salen del cliente y del número de cuenta; sin repositorio de clientes van en {@code null}.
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
		String titular = clientes == null ? null
				: clientes.findById(cuenta.getClienteId()).map(c -> c.getNombreCompleto()).orElse(null);
		String numero = cuenta.getNumero();
		String ultimos4 = numero == null ? null : numero.substring(Math.max(0, numero.length() - 4));
		return new ResumenCuenta(cuentaId, cuenta.getEstado() == EstadoCuenta.ACTIVA, cuenta.getSaldo(), retiradoHoy,
				titular, ultimos4);
	}

	/**
	 * Descuenta del saldo el monto de un cargo y registra el movimiento con la fecha contable de hoy.
	 *
	 * @param cuentaId identificador de la cuenta
	 * @param operacionId identificador de la operación que origina el cargo
	 * @param concepto razón del cargo
	 * @param monto importe a descontar
	 * @throws CuentaNoEncontrada si la cuenta no existe
	 */
	@Override
	@Transactional
	public void cargar(UUID cuentaId, UUID operacionId, Concepto concepto, BigDecimal monto) {
		CuentaEntidad cuenta = cuentas.buscarParaActualizar(cuentaId)
				.orElseThrow(() -> new CuentaNoEncontrada(cuentaId));
		Instant ahora = reloj.instant();
		BigDecimal saldo = cuenta.getSaldo().subtract(monto);
		cuenta.setSaldo(saldo);
		cuenta.setActualizadoEn(ahora);
		TipoMovimiento tipo = concepto == Concepto.RETIRO ? TipoMovimiento.CARGO_RETIRO
				: TipoMovimiento.CARGO_COMISION;
		movimientos.save(new MovimientoCuentaEntidad(UUID.randomUUID(), cuentaId, operacionId, tipo, monto, saldo,
				LocalDate.now(reloj), ahora));
	}

	/**
	 * Devuelve al saldo el monto de un cargo y registra el abono con la fecha contable del cargo original.
	 *
	 * @param cuentaId identificador de la cuenta
	 * @param operacionId identificador de la operación que originó el cargo
	 * @param concepto razón del cargo que se revierte
	 * @param monto importe a devolver
	 * @throws CuentaNoEncontrada si la cuenta no existe
	 * @throws IllegalStateException si no hay un cargo original que revertir
	 */
	@Override
	@Transactional
	public void abonarReverso(UUID cuentaId, UUID operacionId, Concepto concepto, BigDecimal monto) {
		CuentaEntidad cuenta = cuentas.buscarParaActualizar(cuentaId)
				.orElseThrow(() -> new CuentaNoEncontrada(cuentaId));
		boolean retiro = concepto == Concepto.RETIRO;
		MovimientoCuentaEntidad cargo = movimientos
				.findByOperacionIdAndTipo(operacionId,
						retiro ? TipoMovimiento.CARGO_RETIRO : TipoMovimiento.CARGO_COMISION)
				.orElseThrow(() -> new IllegalStateException("No hay cargo que revertir para la operación " + operacionId));
		Instant ahora = reloj.instant();
		BigDecimal saldo = cuenta.getSaldo().add(monto);
		cuenta.setSaldo(saldo);
		cuenta.setActualizadoEn(ahora);
		movimientos.save(new MovimientoCuentaEntidad(UUID.randomUUID(), cuentaId, operacionId,
				retiro ? TipoMovimiento.ABONO_REVERSO_RETIRO : TipoMovimiento.ABONO_REVERSO_COMISION, monto, saldo,
				cargo.getFechaContable(), ahora));
	}
}
