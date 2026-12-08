package com.caj_app.cajero.auditoria.aplicacion;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.jdbc.core.JdbcTemplate;

import com.caj_app.cajero.api.EventoBitacora;
import com.caj_app.cajero.api.Resultado;
import com.caj_app.cajero.api.TipoEvento;
import com.caj_app.cajero.auditoria.infraestructura.BitacoraSoloInsercion;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class ServicioBitacoraTest {

	private static final Instant AHORA = Instant.parse("2026-01-15T18:00:00Z");

	@Autowired
	private BitacoraSoloInsercion repositorio;

	@Autowired
	private JdbcTemplate jdbc;

	private ServicioBitacora servicio;

	@BeforeEach
	void armarServicio() {
		servicio = new ServicioBitacora(repositorio, Clock.fixed(AHORA, ZoneOffset.UTC));
	}

	@Test
	void registrarUnEventoGuardaUnaFilaConSusValoresYLaHoraDelReloj() {
		UUID cuentaId = UUID.randomUUID();

		servicio.registrar(new EventoBitacora(TipoEvento.INTENTO_RECHAZADO, Resultado.RECHAZADO, "LIMITE_DIARIO",
				new BigDecimal("1000"), cuentaId));

		assertThat(filas()).singleElement().satisfies(fila -> {
			assertThat(fila.tipoEvento()).isEqualTo("INTENTO_RECHAZADO");
			assertThat(fila.resultado()).isEqualTo("RECHAZADO");
			assertThat(fila.motivo()).isEqualTo("LIMITE_DIARIO");
			assertThat(fila.monto()).isEqualByComparingTo("1000");
			assertThat(fila.cuentaId()).isEqualTo(cuentaId);
			assertThat(fila.ocurridoEn()).isEqualTo(AHORA);
		});
	}

	@Test
	void registrarDosEventosAgregaDosFilasEnOrdenSinModificarLaPrimera() {
		UUID primeraCuenta = UUID.randomUUID();
		UUID segundaCuenta = UUID.randomUUID();
		servicio.registrar(new EventoBitacora(TipoEvento.INTENTO_RECHAZADO, Resultado.RECHAZADO, "LIMITE_DIARIO",
				new BigDecimal("1000"), primeraCuenta));
		Fila primera = filas().getFirst();

		servicio.registrar(new EventoBitacora(TipoEvento.INTENTO_RECHAZADO, Resultado.RECHAZADO,
				"SALDO_INSUFICIENTE", new BigDecimal("400"), segundaCuenta));

		List<Fila> filas = filas();
		assertThat(filas).extracting(Fila::cuentaId).containsExactly(primeraCuenta, segundaCuenta);
		assertThat(filas.get(0)).isEqualTo(primera);
		assertThat(filas.get(1).motivo()).isEqualTo("SALDO_INSUFICIENTE");
		assertThat(filas.get(1).monto()).isEqualByComparingTo("400");
	}

	/** Todas las filas de la bitácora, en orden de inserción. */
	private List<Fila> filas() {
		return jdbc.query("""
				select id, ocurrido_en, tipo_evento, resultado, motivo, monto, cuenta_id
				from cajero.bitacora order by id""",
				(rs, numero) -> new Fila(rs.getLong("id"),
						rs.getObject("ocurrido_en", OffsetDateTime.class).toInstant(),
						rs.getString("tipo_evento"), rs.getString("resultado"), rs.getString("motivo"),
						rs.getBigDecimal("monto"), rs.getObject("cuenta_id", UUID.class)));
	}

	private record Fila(long id, Instant ocurridoEn, String tipoEvento, String resultado, String motivo,
			BigDecimal monto, UUID cuentaId) {
	}
}
