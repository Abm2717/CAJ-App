package com.caj_app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.caj_app.cuentas.dominio.EstadoCuenta;
import com.caj_app.cuentas.dominio.TipoMovimiento;

/**
 * La base H2 se comparte entre contextos de prueba, así que todo se mide por cuenta o como
 * diferencia entre antes y después.
 */
@SpringBootTest
class VistaPreviaSinEfectosTest {

	@Autowired
	private WebApplicationContext contexto;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private Clock reloj;

	private MockMvc mockMvc;

	@BeforeEach
	void armarMockMvc() {
		mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
	}

	@Test
	void laVistaPreviaNoMueveDineroNiRegistraNada() throws Exception {
		UUID cuentaId = insertarCuenta(EstadoCuenta.ACTIVA, "6000.00");
		Map<String, Object> antes = estado(cuentaId);

		vistaPrevia(cuentaId, "5000")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.comision.total").value(34.80))
				.andExpect(jsonPath("$.saldoResultante").value(965.20));

		assertThat(estado(cuentaId)).isEqualTo(antes);
	}

	@Test
	void repetirLaVistaPreviaNoConsumeElLimiteDiario() throws Exception {
		UUID cuentaId = insertarCuenta(EstadoCuenta.ACTIVA, "100000.00");
		insertarMovimiento(cuentaId, TipoMovimiento.CARGO_RETIRO, "8000.00", LocalDate.now(reloj));
		assertMontosDisponibles(cuentaId, "[200, 400, 600, 800, 1000]");

		vistaPrevia(cuentaId, "1000").andExpect(status().isOk());
		vistaPrevia(cuentaId, "1000").andExpect(status().isOk());

		assertMontosDisponibles(cuentaId, "[200, 400, 600, 800, 1000]");
	}

	@Test
	void unaVistaPreviaRechazadaNoDejaRastroEnLaBitacora() throws Exception {
		UUID cuentaId = insertarCuenta(EstadoCuenta.ACTIVA, "500.00");

		vistaPrevia(cuentaId, "1000")
				.andExpect(status().is(422))
				.andExpect(jsonPath("$.motivo").value("SALDO_INSUFICIENTE"));

		assertThat(contarPorCuenta("cajero.bitacora", cuentaId)).isZero();

		// Control: el mismo retiro por POST sí queda en la bitácora.
		mockMvc.perform(post("/api/retiros")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"cuentaId": "%s", "monto": 1000}
						""".formatted(cuentaId)))
				.andExpect(status().is(422));

		assertThat(contarPorCuenta("cajero.bitacora", cuentaId)).isEqualTo(1);
	}

	@Test
	void cuentaInexistenteResponde404() throws Exception {
		UUID cuentaId = UUID.randomUUID();

		vistaPrevia(cuentaId, "1000")
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.detail").value(containsString(cuentaId.toString())));
	}

	private ResultActions vistaPrevia(UUID cuentaId, String monto) throws Exception {
		return mockMvc.perform(get("/api/retiros/vista-previa")
				.param("cuentaId", cuentaId.toString())
				.param("monto", monto));
	}

	private void assertMontosDisponibles(UUID cuentaId, String esperados) throws Exception {
		mockMvc.perform(get("/api/retiros/montos").param("cuentaId", cuentaId.toString()))
				.andExpect(status().isOk())
				.andExpect(content().json(esperados, JsonCompareMode.STRICT));
	}

	/** Todo lo que un retiro podría modificar. */
	private Map<String, Object> estado(UUID cuentaId) {
		Map<String, Object> estado = new LinkedHashMap<>();
		estado.put("cuenta", jdbc.queryForMap(
				"select saldo, version, actualizado_en from cuentas.cuenta where id = ?", cuentaId));
		estado.put("movimientos", contarPorCuenta("cuentas.movimiento_cuenta", cuentaId));
		estado.put("bitacora", contarPorCuenta("cajero.bitacora", cuentaId));
		estado.put("retiros", contarPorCuenta("retiros.retiro", cuentaId));
		estado.put("claves", contarPorCuenta("retiros.clave_idempotencia", cuentaId));
		estado.put("recibos", numero("select count(*) from retiros.recibo"));
		estado.put("reservas", numero("select count(*) from cajero.reserva_efectivo"));
		estado.put("billetesDisponibles",
				numero("select coalesce(sum(disponibles), 0) from cajero.inventario_billete"));
		estado.put("billetesReservados",
				numero("select coalesce(sum(reservados), 0) from cajero.inventario_billete"));
		return estado;
	}

	private long contarPorCuenta(String tabla, UUID cuentaId) {
		return jdbc.queryForObject("select count(*) from " + tabla + " where cuenta_id = ?", Long.class, cuentaId);
	}

	private long numero(String consulta) {
		return jdbc.queryForObject(consulta, Long.class);
	}

	private UUID insertarCuenta(EstadoCuenta estado, String saldo) {
		UUID clienteId = UUID.randomUUID();
		jdbc.update("insert into cuentas.cliente (id, nombre_completo, creado_en) values (?, ?, ?)",
				clienteId, "Persona de Prueba", ahora());
		UUID cuentaId = UUID.randomUUID();
		jdbc.update("""
				insert into cuentas.cuenta
				(id, cliente_id, numero, saldo, moneda, estado, version, actualizado_en)
				values (?, ?, ?, ?, 'MXN', ?, 0, ?)""",
				cuentaId, clienteId, cuentaId.toString().substring(0, 20), new BigDecimal(saldo), estado.name(),
				ahora());
		return cuentaId;
	}

	private void insertarMovimiento(UUID cuentaId, TipoMovimiento tipo, String monto, LocalDate fechaContable) {
		jdbc.update("""
				insert into cuentas.movimiento_cuenta
				(id, cuenta_id, operacion_id, tipo, monto, saldo_resultante, fecha_contable, creado_en)
				values (?, ?, ?, ?, ?, 0, ?, ?)""",
				UUID.randomUUID(), cuentaId, UUID.randomUUID(), tipo.name(), new BigDecimal(monto), fechaContable,
				ahora());
	}

	private OffsetDateTime ahora() {
		return reloj.instant().atOffset(ZoneOffset.UTC);
	}
}
