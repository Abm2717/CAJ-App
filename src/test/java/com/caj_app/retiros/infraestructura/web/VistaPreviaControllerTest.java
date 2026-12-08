package com.caj_app.retiros.infraestructura.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.caj_app.cuentas.api.CuentaNoEncontrada;
import com.caj_app.retiros.aplicacion.PrevisualizarRetiro;
import com.caj_app.retiros.dominio.Comision;
import com.caj_app.retiros.dominio.MontoInvalido;
import com.caj_app.retiros.dominio.MotivoRechazo;
import com.caj_app.retiros.dominio.RetiroRechazado;
import com.caj_app.retiros.dominio.VistaPrevia;

@WebMvcTest(VistaPreviaController.class)
class VistaPreviaControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private PrevisualizarRetiro previsualizarRetiro;

	@Test
	void unaVistaPreviaAceptadaResponde200ConElDesglose() throws Exception {
		UUID cuentaId = UUID.randomUUID();
		Comision comision = new Comision(new BigDecimal("30.00"), new BigDecimal("4.80"), new BigDecimal("34.80"));
		when(previsualizarRetiro.previsualizar(any(), any())).thenReturn(new VistaPrevia(new BigDecimal("1000.00"),
				comision, new BigDecimal("5000.00"), new BigDecimal("3965.20")));

		mockMvc.perform(getVistaPrevia(cuentaId.toString(), "1000"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.monto").value(1000.00))
				.andExpect(jsonPath("$.comision.base").value(30.00))
				.andExpect(jsonPath("$.comision.iva").value(4.80))
				.andExpect(jsonPath("$.comision.total").value(34.80))
				.andExpect(jsonPath("$.saldoActual").value(5000.00))
				.andExpect(jsonPath("$.saldoResultante").value(3965.20));

		ArgumentCaptor<UUID> cuenta = ArgumentCaptor.forClass(UUID.class);
		ArgumentCaptor<BigDecimal> monto = ArgumentCaptor.forClass(BigDecimal.class);
		verify(previsualizarRetiro).previsualizar(cuenta.capture(), monto.capture());
		assertThat(cuenta.getValue()).isEqualTo(cuentaId);
		assertThat(monto.getValue()).isEqualByComparingTo("1000");
	}

	@ParameterizedTest
	@EnumSource(MotivoRechazo.class)
	void unaVistaPreviaRechazadaResponde422ConElMotivo(MotivoRechazo motivo) throws Exception {
		when(previsualizarRetiro.previsualizar(any(), any())).thenThrow(new RetiroRechazado(motivo));

		mockMvc.perform(getVistaPrevia(UUID.randomUUID().toString(), "1000"))
				.andExpect(status().is(422))
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(422))
				.andExpect(jsonPath("$.motivo").value(motivo.name()));
	}

	@ParameterizedTest
	@CsvSource(nullValues = "AUSENTE", value = {
			"AUSENTE, 1000",
			"4b0b6c1e-2f4a-4a55-9c1e-8a3f1d2b7c90, AUSENTE",
			"no-es-un-uuid, 1000",
			"4b0b6c1e-2f4a-4a55-9c1e-8a3f1d2b7c90, abc",
			"4b0b6c1e-2f4a-4a55-9c1e-8a3f1d2b7c90, ''"
	})
	void unParametroAusenteVacioOMalFormadoResponde400(String cuentaId, String monto) throws Exception {
		mockMvc.perform(getVistaPrevia(cuentaId, monto))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(previsualizarRetiro);
	}

	@Test
	void unMontoInvalidoResponde400() throws Exception {
		when(previsualizarRetiro.previsualizar(any(), any())).thenThrow(new MontoInvalido(BigDecimal.ZERO));

		mockMvc.perform(getVistaPrevia(UUID.randomUUID().toString(), "0"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void unaCuentaInexistenteResponde404() throws Exception {
		UUID cuentaId = UUID.randomUUID();
		when(previsualizarRetiro.previsualizar(any(), any())).thenThrow(new CuentaNoEncontrada(cuentaId));

		mockMvc.perform(getVistaPrevia(cuentaId.toString(), "1000"))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.detail").value(containsString(cuentaId.toString())));
	}

	/** Un parámetro {@code null} no se envía. */
	private static MockHttpServletRequestBuilder getVistaPrevia(String cuentaId, String monto) {
		MockHttpServletRequestBuilder peticion = get("/api/retiros/vista-previa");
		if (cuentaId != null) {
			peticion.param("cuentaId", cuentaId);
		}
		if (monto != null) {
			peticion.param("monto", monto);
		}
		return peticion;
	}
}
