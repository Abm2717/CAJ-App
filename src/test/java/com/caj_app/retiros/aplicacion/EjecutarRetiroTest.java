package com.caj_app.retiros.aplicacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.caj_app.cajero.api.Bitacora;
import com.caj_app.cajero.api.EfectivoCajero;
import com.caj_app.cajero.api.EventoBitacora;
import com.caj_app.cajero.api.Resultado;
import com.caj_app.cajero.api.TipoEvento;
import com.caj_app.cuentas.api.ConsultaCuentas;
import com.caj_app.cuentas.api.OperacionesCuenta;
import com.caj_app.cuentas.api.ResumenCuenta;
import com.caj_app.retiros.dominio.MotivoRechazo;
import com.caj_app.retiros.dominio.RetiroRechazado;
import com.caj_app.retiros.dominio.puerto.Dispensador;

class EjecutarRetiroTest {

	private final BitacoraEnMemoria bitacora = new BitacoraEnMemoria();
	private final OperacionesCuenta operacionesCuenta = mock(OperacionesCuenta.class);
	private final EfectivoCajero efectivoCajero = mock(EfectivoCajero.class);
	private final Dispensador dispensador = mock(Dispensador.class);

	@Test
	void unRetiroSinSaldoSuficienteSeRechazaYQuedaEnLaBitacora() {
		UUID cuentaId = UUID.randomUUID();
		ConsultaCuentas consultaCuentas = id -> new ResumenCuenta(id, true, new BigDecimal("500.00"),
				BigDecimal.ZERO);
		EjecutarRetiro ejecutarRetiro = new EjecutarRetiro(consultaCuentas, operacionesCuenta, efectivoCajero,
				bitacora, dispensador);

		assertThatExceptionOfType(RetiroRechazado.class)
				.isThrownBy(() -> ejecutarRetiro.ejecutar(new SolicitudRetiro(cuentaId, new BigDecimal("1000"))))
				.satisfies(rechazo -> assertThat(rechazo.getMotivo()).isEqualTo(MotivoRechazo.SALDO_INSUFICIENTE));

		assertThat(bitacora.eventos).singleElement().satisfies(evento -> {
			assertThat(evento.tipo()).isEqualTo(TipoEvento.INTENTO_RECHAZADO);
			assertThat(evento.resultado()).isEqualTo(Resultado.RECHAZADO);
			assertThat(evento.motivo()).isEqualTo("SALDO_INSUFICIENTE");
			assertThat(evento.monto()).isEqualByComparingTo("1000");
			assertThat(evento.cuentaId()).isEqualTo(cuentaId);
		});
		verifyNoInteractions(operacionesCuenta, efectivoCajero, dispensador);
	}

	@Test
	void unRetiroQuePasaDelLimiteDiarioSeRechazaYQuedaEnLaBitacora() {
		UUID cuentaId = UUID.randomUUID();
		ConsultaCuentas consultaCuentas = id -> new ResumenCuenta(id, true, new BigDecimal("100000.00"),
				new BigDecimal("8200.00"));
		EjecutarRetiro ejecutarRetiro = new EjecutarRetiro(consultaCuentas, operacionesCuenta, efectivoCajero,
				bitacora, dispensador);

		assertThatExceptionOfType(RetiroRechazado.class)
				.isThrownBy(() -> ejecutarRetiro.ejecutar(new SolicitudRetiro(cuentaId, new BigDecimal("1000"))))
				.satisfies(rechazo -> assertThat(rechazo.getMotivo()).isEqualTo(MotivoRechazo.LIMITE_DIARIO));

		assertThat(bitacora.eventos).singleElement().satisfies(evento -> {
			assertThat(evento.tipo()).isEqualTo(TipoEvento.INTENTO_RECHAZADO);
			assertThat(evento.resultado()).isEqualTo(Resultado.RECHAZADO);
			assertThat(evento.motivo()).isEqualTo("LIMITE_DIARIO");
			assertThat(evento.monto()).isEqualByComparingTo("1000");
			assertThat(evento.cuentaId()).isEqualTo(cuentaId);
		});
		verifyNoInteractions(operacionesCuenta, efectivoCajero, dispensador);
	}

	@Test
	void unMontoQueNoEsMultiploDe200SeRechazaYQuedaEnLaBitacora() {
		UUID cuentaId = UUID.randomUUID();
		ConsultaCuentas consultaCuentas = id -> new ResumenCuenta(id, true, new BigDecimal("100000.00"),
				BigDecimal.ZERO);
		EjecutarRetiro ejecutarRetiro = new EjecutarRetiro(consultaCuentas, operacionesCuenta, efectivoCajero,
				bitacora, dispensador);

		assertThatExceptionOfType(RetiroRechazado.class)
				.isThrownBy(() -> ejecutarRetiro.ejecutar(new SolicitudRetiro(cuentaId, new BigDecimal("300"))))
				.satisfies(rechazo -> assertThat(rechazo.getMotivo())
						.isEqualTo(MotivoRechazo.MONTO_NO_MULTIPLO_DE_200));

		assertThat(bitacora.eventos).singleElement().satisfies(evento -> {
			assertThat(evento.tipo()).isEqualTo(TipoEvento.INTENTO_RECHAZADO);
			assertThat(evento.resultado()).isEqualTo(Resultado.RECHAZADO);
			assertThat(evento.motivo()).isEqualTo("MONTO_NO_MULTIPLO_DE_200");
			assertThat(evento.monto()).isEqualByComparingTo("300");
			assertThat(evento.cuentaId()).isEqualTo(cuentaId);
		});
		verifyNoInteractions(operacionesCuenta, efectivoCajero, dispensador);
	}

	private static class BitacoraEnMemoria implements Bitacora {

		private final List<EventoBitacora> eventos = new ArrayList<>();

		@Override
		public void registrar(EventoBitacora evento) {
			eventos.add(evento);
		}
	}
}
