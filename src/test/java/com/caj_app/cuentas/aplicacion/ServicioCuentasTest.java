package com.caj_app.cuentas.aplicacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.jdbc.core.JdbcTemplate;

import com.caj_app.cuentas.api.CuentaNoEncontrada;
import com.caj_app.cuentas.api.ResumenCuenta;
import com.caj_app.cuentas.dominio.EstadoCuenta;
import com.caj_app.cuentas.dominio.TipoMovimiento;
import com.caj_app.cuentas.infraestructura.persistencia.CuentaJpaRepositorio;
import com.caj_app.cuentas.infraestructura.persistencia.MovimientoCuentaJpaRepositorio;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class ServicioCuentasTest {

	/** 15 de enero a las 22:00 en Hermosillo, que en UTC ya es 16 de enero. */
	private static final Instant AHORA = Instant.parse("2026-01-16T05:00:00Z");
	private static final LocalDate HOY = LocalDate.of(2026, 1, 15);

	@Autowired
	private CuentaJpaRepositorio cuentas;

	@Autowired
	private MovimientoCuentaJpaRepositorio movimientos;

	@Autowired
	private JdbcTemplate jdbc;

	private ServicioCuentas servicio;

	@BeforeEach
	void armarServicio() {
		servicio = new ServicioCuentas(cuentas, movimientos,
				Clock.fixed(AHORA, ZoneId.of("America/Hermosillo")));
	}

	@Test
	void unaCuentaActivaDevuelveSuSaldo() {
		UUID cuentaId = insertarCuenta(EstadoCuenta.ACTIVA, "6000.00");

		ResumenCuenta resumen = servicio.consultar(cuentaId);

		assertThat(resumen.cuentaId()).isEqualTo(cuentaId);
		assertThat(resumen.activa()).isTrue();
		assertThat(resumen.saldo()).isEqualByComparingTo("6000");
		assertThat(resumen.retiradoHoy()).isEqualByComparingTo("0");
	}

	@Test
	void unaCuentaBloqueadaNoEstaActiva() {
		UUID cuentaId = insertarCuenta(EstadoCuenta.BLOQUEADA, "6000.00");

		assertThat(servicio.consultar(cuentaId).activa()).isFalse();
	}

	@Test
	void retiradoHoySumaLosCargosDeRetiroDelDia() {
		UUID cuentaId = insertarCuenta(EstadoCuenta.ACTIVA, "6000.00");
		insertarMovimiento(cuentaId, TipoMovimiento.CARGO_RETIRO, "1000.00", HOY);
		insertarMovimiento(cuentaId, TipoMovimiento.CARGO_RETIRO, "400.00", HOY);
		UUID otraCuenta = insertarCuenta(EstadoCuenta.ACTIVA, "6000.00");
		insertarMovimiento(otraCuenta, TipoMovimiento.CARGO_RETIRO, "800.00", HOY);

		assertThat(servicio.consultar(cuentaId).retiradoHoy()).isEqualByComparingTo("1400");
	}

	@Test
	void retiradoHoyRestaLosReversosDeRetiroDelDia() {
		UUID cuentaId = insertarCuenta(EstadoCuenta.ACTIVA, "6000.00");
		insertarMovimiento(cuentaId, TipoMovimiento.CARGO_RETIRO, "1000.00", HOY);
		UUID operacionRevertida = insertarMovimiento(cuentaId, TipoMovimiento.CARGO_RETIRO, "400.00", HOY);
		insertarMovimiento(cuentaId, operacionRevertida, TipoMovimiento.ABONO_REVERSO_RETIRO, "400.00", HOY);

		assertThat(servicio.consultar(cuentaId).retiradoHoy()).isEqualByComparingTo("1000");
	}

	@Test
	void retiradoHoyIgnoraLaComisionYLosMovimientosDeOtrosDias() {
		UUID cuentaId = insertarCuenta(EstadoCuenta.ACTIVA, "6000.00");
		insertarMovimiento(cuentaId, TipoMovimiento.CARGO_RETIRO, "1000.00", HOY);
		insertarMovimiento(cuentaId, TipoMovimiento.CARGO_COMISION, "34.80", HOY);
		insertarMovimiento(cuentaId, TipoMovimiento.CARGO_RETIRO, "600.00", HOY.minusDays(1));
		// El día siguiente es la fecha que daría el reloj si se leyera en UTC.
		insertarMovimiento(cuentaId, TipoMovimiento.CARGO_RETIRO, "200.00", HOY.plusDays(1));

		assertThat(servicio.consultar(cuentaId).retiradoHoy()).isEqualByComparingTo("1000");
	}

	@Test
	void retiradoHoyNoRestaElReversoDeUnRetiroDeOtroDia() {
		UUID cuentaId = insertarCuenta(EstadoCuenta.ACTIVA, "6000.00");
		insertarMovimiento(cuentaId, TipoMovimiento.CARGO_RETIRO, "1000.00", HOY);
		// El reverso hereda la fecha contable del cargo, aunque se aplique hoy.
		LocalDate ayer = HOY.minusDays(1);
		UUID operacionDeAyer = insertarMovimiento(cuentaId, TipoMovimiento.CARGO_RETIRO, "600.00", ayer);
		insertarMovimiento(cuentaId, operacionDeAyer, TipoMovimiento.ABONO_REVERSO_RETIRO, "600.00", ayer);

		assertThat(servicio.consultar(cuentaId).retiradoHoy()).isEqualByComparingTo("1000");
	}

	@Test
	void retiradoHoyNoRestaElReversoDeLaComision() {
		UUID cuentaId = insertarCuenta(EstadoCuenta.ACTIVA, "6000.00");
		insertarMovimiento(cuentaId, TipoMovimiento.CARGO_RETIRO, "1000.00", HOY);
		UUID operacionRevertida = insertarMovimiento(cuentaId, TipoMovimiento.CARGO_COMISION, "34.80", HOY);
		insertarMovimiento(cuentaId, operacionRevertida, TipoMovimiento.ABONO_REVERSO_COMISION, "34.80", HOY);

		assertThat(servicio.consultar(cuentaId).retiradoHoy()).isEqualByComparingTo("1000");
	}

	@Test
	void retiradoHoyNoRestaLosReversosDeOtraCuenta() {
		UUID cuentaId = insertarCuenta(EstadoCuenta.ACTIVA, "6000.00");
		insertarMovimiento(cuentaId, TipoMovimiento.CARGO_RETIRO, "1000.00", HOY);
		UUID otraCuenta = insertarCuenta(EstadoCuenta.ACTIVA, "6000.00");
		UUID operacionAjena = insertarMovimiento(otraCuenta, TipoMovimiento.CARGO_RETIRO, "800.00", HOY);
		insertarMovimiento(otraCuenta, operacionAjena, TipoMovimiento.ABONO_REVERSO_RETIRO, "800.00", HOY);

		assertThat(servicio.consultar(cuentaId).retiradoHoy()).isEqualByComparingTo("1000");
	}

	@Test
	void unaCuentaInexistenteLanzaCuentaNoEncontrada() {
		UUID cuentaId = UUID.randomUUID();

		assertThatExceptionOfType(CuentaNoEncontrada.class)
				.isThrownBy(() -> servicio.consultar(cuentaId))
				.withMessageContaining(cuentaId.toString());
	}

	private UUID insertarCuenta(EstadoCuenta estado, String saldo) {
		UUID clienteId = UUID.randomUUID();
		jdbc.update("insert into cuentas.cliente (id, nombre_completo, creado_en) values (?, ?, ?)",
				clienteId, "Persona de Prueba", AHORA.atOffset(ZoneOffset.UTC));
		UUID cuentaId = UUID.randomUUID();
		jdbc.update("""
				insert into cuentas.cuenta
				(id, cliente_id, numero, saldo, moneda, estado, version, actualizado_en)
				values (?, ?, ?, ?, 'MXN', ?, 0, ?)""",
				cuentaId, clienteId, cuentaId.toString().substring(0, 20), new BigDecimal(saldo), estado.name(),
				AHORA.atOffset(ZoneOffset.UTC));
		return cuentaId;
	}

	/** Inserta un movimiento de una operación nueva y devuelve el id de la operación. */
	private UUID insertarMovimiento(UUID cuentaId, TipoMovimiento tipo, String monto, LocalDate fechaContable) {
		UUID operacionId = UUID.randomUUID();
		insertarMovimiento(cuentaId, operacionId, tipo, monto, fechaContable);
		return operacionId;
	}

	/** creado_en siempre es AHORA: el día de un movimiento lo da su fecha_contable. */
	private void insertarMovimiento(UUID cuentaId, UUID operacionId, TipoMovimiento tipo, String monto,
			LocalDate fechaContable) {
		jdbc.update("""
				insert into cuentas.movimiento_cuenta
				(id, cuenta_id, operacion_id, tipo, monto, saldo_resultante, fecha_contable, creado_en)
				values (?, ?, ?, ?, ?, 0, ?, ?)""",
				UUID.randomUUID(), cuentaId, operacionId, tipo.name(), new BigDecimal(monto), fechaContable,
				AHORA.atOffset(ZoneOffset.UTC));
	}
}
