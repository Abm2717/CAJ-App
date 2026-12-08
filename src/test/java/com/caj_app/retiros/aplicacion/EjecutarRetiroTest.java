package com.caj_app.retiros.aplicacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import com.caj_app.cajero.api.Bitacora;
import com.caj_app.cajero.api.EfectivoCajero;
import com.caj_app.cajero.api.EventoBitacora;
import com.caj_app.cajero.api.Resultado;
import com.caj_app.cajero.api.TipoEvento;
import com.caj_app.cuentas.api.Concepto;
import com.caj_app.cuentas.api.ConsultaCuentas;
import com.caj_app.cuentas.api.OperacionesCuenta;
import com.caj_app.cuentas.api.ResumenCuenta;
import com.caj_app.retiros.dominio.MotivoRechazo;
import com.caj_app.retiros.dominio.Recibo;
import com.caj_app.retiros.dominio.RetiroNoEntregado;
import com.caj_app.retiros.dominio.RetiroRechazado;
import com.caj_app.retiros.dominio.puerto.Dispensador;
import com.caj_app.retiros.dominio.puerto.GeneradorFolio;
import com.caj_app.retiros.dominio.puerto.ResultadoDispensacion;

class EjecutarRetiroTest {

	private final BitacoraEnMemoria bitacora = new BitacoraEnMemoria();
	private final OperacionesCuenta operacionesCuenta = mock(OperacionesCuenta.class);
	private final EfectivoCajero efectivoCajero = mock(EfectivoCajero.class);
	private final Dispensador dispensador = mock(Dispensador.class);
	private final GeneradorFolio generadorFolio = mock(GeneradorFolio.class);
	private final Clock reloj = Clock.fixed(Instant.parse("2026-12-07T10:15:30Z"), ZoneOffset.UTC);

	@Test
	void unRetiroSinSaldoSuficienteSeRechazaYQuedaEnLaBitacora() {
		UUID cuentaId = UUID.randomUUID();
		ConsultaCuentas consultaCuentas = id -> new ResumenCuenta(id, true, new BigDecimal("500.00"),
				BigDecimal.ZERO, null, null);
		EjecutarRetiro ejecutarRetiro = new EjecutarRetiro(consultaCuentas, operacionesCuenta, efectivoCajero,
				bitacora, dispensador, generadorFolio, reloj);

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
				new BigDecimal("8200.00"), null, null);
		EjecutarRetiro ejecutarRetiro = new EjecutarRetiro(consultaCuentas, operacionesCuenta, efectivoCajero,
				bitacora, dispensador, generadorFolio, reloj);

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
				BigDecimal.ZERO, null, null);
		EjecutarRetiro ejecutarRetiro = new EjecutarRetiro(consultaCuentas, operacionesCuenta, efectivoCajero,
				bitacora, dispensador, generadorFolio, reloj);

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

	@Test
	void unRetiroValidoDispensaElMontoYDevuelveElRecibo() {
		when(dispensador.dispensar(any(), any())).thenReturn(ResultadoDispensacion.EXITO);

		Recibo recibo = retirarMilDeUnaCuentaConSaldo(UUID.randomUUID());

		ArgumentCaptor<BigDecimal> dispensado = ArgumentCaptor.forClass(BigDecimal.class);
		verify(dispensador).dispensar(any(), dispensado.capture());
		assertThat(dispensado.getValue()).isEqualByComparingTo("1000");
		assertThat(recibo.montoRetirado()).isEqualByComparingTo("1000");
		assertThat(recibo.comisionCobrada()).isEqualByComparingTo("34.80");
	}

	@Test
	void reservaElEfectivoAntesDeDispensarConElIdDelRetiro() {
		when(dispensador.dispensar(any(), any())).thenReturn(ResultadoDispensacion.EXITO);

		Recibo recibo = retirarMilDeUnaCuentaConSaldo(UUID.randomUUID());

		InOrder orden = inOrder(efectivoCajero, dispensador);
		ArgumentCaptor<BigDecimal> reservado = ArgumentCaptor.forClass(BigDecimal.class);
		orden.verify(efectivoCajero).reservar(eq(recibo.retiroId()), reservado.capture());
		orden.verify(dispensador).dispensar(eq(recibo.retiroId()), any());
		assertThat(reservado.getValue()).isEqualByComparingTo("1000");
	}

	@Test
	void cargaElRetiroYLaComisionEntreLaReservaYLaDispensacion() {
		UUID cuentaId = UUID.randomUUID();
		when(dispensador.dispensar(any(), any())).thenReturn(ResultadoDispensacion.EXITO);

		Recibo recibo = retirarMilDeUnaCuentaConSaldo(cuentaId);

		InOrder orden = inOrder(efectivoCajero, operacionesCuenta, dispensador);
		ArgumentCaptor<BigDecimal> retiro = ArgumentCaptor.forClass(BigDecimal.class);
		ArgumentCaptor<BigDecimal> comision = ArgumentCaptor.forClass(BigDecimal.class);
		orden.verify(efectivoCajero).reservar(eq(recibo.retiroId()), any());
		orden.verify(operacionesCuenta).cargar(eq(cuentaId), eq(recibo.retiroId()), eq(Concepto.RETIRO),
				retiro.capture());
		orden.verify(operacionesCuenta).cargar(eq(cuentaId), eq(recibo.retiroId()), eq(Concepto.COMISION),
				comision.capture());
		orden.verify(dispensador).dispensar(eq(recibo.retiroId()), any());
		assertThat(retiro.getValue()).isEqualByComparingTo("1000");
		assertThat(comision.getValue()).isEqualByComparingTo("34.80");
	}

	@Test
	void elCargoAplicadoYaEstaEnLaBitacoraAlDispensar() {
		UUID cuentaId = UUID.randomUUID();
		List<EventoBitacora> eventosAlDispensar = new ArrayList<>();
		when(dispensador.dispensar(any(), any())).thenAnswer(llamada -> {
			eventosAlDispensar.addAll(bitacora.eventos);
			return ResultadoDispensacion.EXITO;
		});

		retirarMilDeUnaCuentaConSaldo(cuentaId);

		assertThat(eventosAlDispensar).singleElement().satisfies(evento -> {
			assertThat(evento.tipo()).isEqualTo(TipoEvento.CARGO_APLICADO);
			assertThat(evento.resultado()).isEqualTo(Resultado.EN_CURSO);
			assertThat(evento.motivo()).isNull();
			assertThat(evento.monto()).isEqualByComparingTo("1000");
			assertThat(evento.cuentaId()).isEqualTo(cuentaId);
		});
	}

	@Test
	void trasUnaEntregaExitosaSeConfirmaSinLiberarNiRevertir() {
		UUID cuentaId = UUID.randomUUID();
		when(dispensador.dispensar(any(), any())).thenReturn(ResultadoDispensacion.EXITO);

		Recibo recibo = retirarMilDeUnaCuentaConSaldo(cuentaId);

		verify(efectivoCajero).reservar(eq(recibo.retiroId()), any());
		verify(efectivoCajero).confirmarEntrega(recibo.retiroId());
		verifyNoMoreInteractions(efectivoCajero);
		verify(operacionesCuenta).cargar(any(), any(), eq(Concepto.RETIRO), any());
		verify(operacionesCuenta).cargar(any(), any(), eq(Concepto.COMISION), any());
		verifyNoMoreInteractions(operacionesCuenta);
		assertThat(bitacora.eventos).extracting(EventoBitacora::tipo)
				.containsExactly(TipoEvento.CARGO_APLICADO, TipoEvento.RETIRO_COMPLETADO);
		assertThat(bitacora.eventos).last().satisfies(evento -> {
			assertThat(evento.resultado()).isEqualTo(Resultado.EXITOSO);
			assertThat(evento.motivo()).isNull();
			assertThat(evento.monto()).isEqualByComparingTo("1000");
			assertThat(evento.cuentaId()).isEqualTo(cuentaId);
		});
	}

	@Test
	void elReciboLlevaFolioTitularCuentaEnmascaradaYFecha() {
		when(dispensador.dispensar(any(), any())).thenReturn(ResultadoDispensacion.EXITO);
		when(generadorFolio.siguiente()).thenReturn("R-000001");

		Recibo recibo = retirarMilDeUnaCuentaConSaldo(UUID.randomUUID());

		assertThat(recibo.folio()).isEqualTo("R-000001");
		assertThat(recibo.nombreTitular()).isEqualTo("Ana López");
		assertThat(recibo.cuentaEnmascarada()).isEqualTo("****1234");
		assertThat(recibo.emitidoEn()).isEqualTo(Instant.parse("2026-12-07T10:15:30Z"));
	}

	@Test
	void siElDispensadorFallaSeRevierteElCargoYSeLiberaLaReserva() {
		UUID cuentaId = UUID.randomUUID();
		when(dispensador.dispensar(any(), any())).thenReturn(ResultadoDispensacion.FALLA);

		RetiroNoEntregado error = catchThrowableOfType(RetiroNoEntregado.class,
				() -> retirarMilDeUnaCuentaConSaldo(cuentaId));

		ArgumentCaptor<UUID> operacionId = ArgumentCaptor.forClass(UUID.class);
		verify(efectivoCajero).reservar(operacionId.capture(), any());
		assertThat(error).isNotNull();
		assertThat(error.getRetiroId()).isEqualTo(operacionId.getValue());
		ArgumentCaptor<BigDecimal> retiro = ArgumentCaptor.forClass(BigDecimal.class);
		ArgumentCaptor<BigDecimal> comision = ArgumentCaptor.forClass(BigDecimal.class);
		verify(operacionesCuenta).abonarReverso(eq(cuentaId), eq(operacionId.getValue()), eq(Concepto.RETIRO),
				retiro.capture());
		verify(operacionesCuenta).abonarReverso(eq(cuentaId), eq(operacionId.getValue()), eq(Concepto.COMISION),
				comision.capture());
		assertThat(retiro.getValue()).isEqualByComparingTo("1000");
		assertThat(comision.getValue()).isEqualByComparingTo("34.80");
		verify(efectivoCajero).liberar(operacionId.getValue());
		verify(efectivoCajero, never()).confirmarEntrega(any());
		verifyNoInteractions(generadorFolio);
		assertThat(bitacora.eventos).extracting(EventoBitacora::tipo)
				.containsExactly(TipoEvento.CARGO_APLICADO, TipoEvento.RETIRO_REVERTIDO);
		assertThat(bitacora.eventos).last().satisfies(evento -> {
			assertThat(evento.resultado()).isEqualTo(Resultado.REVERTIDO);
			assertThat(evento.motivo()).isEqualTo("FALLA");
			assertThat(evento.monto()).isEqualByComparingTo("1000");
			assertThat(evento.cuentaId()).isEqualTo(cuentaId);
		});
	}

	@ParameterizedTest
	@EnumSource(value = ResultadoDispensacion.class, names = { "PARCIAL", "SIN_RESPUESTA" })
	void unaEntregaParcialOSinRespuestaNoSeConfirmaNiSeLibera(ResultadoDispensacion resultado) {
		when(dispensador.dispensar(any(), any())).thenReturn(resultado);

		assertThatExceptionOfType(IllegalStateException.class)
				.isThrownBy(() -> retirarMilDeUnaCuentaConSaldo(UUID.randomUUID()));

		verify(efectivoCajero, never()).confirmarEntrega(any());
		verify(efectivoCajero, never()).liberar(any());
		verify(operacionesCuenta, never()).abonarReverso(any(), any(), any(), any());
		verifyNoInteractions(generadorFolio);
		assertThat(bitacora.eventos).extracting(EventoBitacora::tipo).containsExactly(TipoEvento.CARGO_APLICADO);
	}

	private Recibo retirarMilDeUnaCuentaConSaldo(UUID cuentaId) {
		ConsultaCuentas consultaCuentas = id -> new ResumenCuenta(id, true, new BigDecimal("6000"),
				BigDecimal.ZERO, "Ana López", "1234");
		EjecutarRetiro ejecutarRetiro = new EjecutarRetiro(consultaCuentas, operacionesCuenta, efectivoCajero,
				bitacora, dispensador, generadorFolio, reloj);
		return ejecutarRetiro.ejecutar(new SolicitudRetiro(cuentaId, new BigDecimal("1000")));
	}

	private static class BitacoraEnMemoria implements Bitacora {

		private final List<EventoBitacora> eventos = new ArrayList<>();

		@Override
		public void registrar(EventoBitacora evento) {
			eventos.add(evento);
		}
	}
}
