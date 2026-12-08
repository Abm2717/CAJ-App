package com.caj_app.retiros.infraestructura.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.caj_app.cuentas.api.CuentaNoEncontrada;
import com.caj_app.retiros.aplicacion.ConsultarMontos;
import com.caj_app.retiros.aplicacion.EjecutarRetiro;
import com.caj_app.retiros.aplicacion.SolicitudRetiro;
import com.caj_app.retiros.dominio.MotivoRechazo;
import com.caj_app.retiros.dominio.Recibo;
import com.caj_app.retiros.dominio.RetiroRechazado;

@WebMvcTest(RetiroController.class)
class RetiroControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private EjecutarRetiro ejecutarRetiro;

	@MockitoBean
	private ConsultarMontos consultarMontos;

	@Test
	void unRetiroAceptadoResponde201ConElRecibo() throws Exception {
		UUID cuentaId = UUID.randomUUID();
		UUID retiroId = UUID.randomUUID();
		when(ejecutarRetiro.ejecutar(any())).thenReturn(new Recibo(retiroId, "R-000001", "****1234",
				"Ana López", new BigDecimal("1000.00"), new BigDecimal("34.80"),
				Instant.parse("2026-12-07T10:15:30Z")));

		mockMvc.perform(postRetiro(cuentaId.toString(), "1000"))
				.andExpect(status().isCreated())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.retiroId").value(retiroId.toString()))
				.andExpect(jsonPath("$.folio").value("R-000001"))
				.andExpect(jsonPath("$.cuentaEnmascarada").value("****1234"))
				.andExpect(jsonPath("$.nombreTitular").value("Ana López"))
				.andExpect(jsonPath("$.montoRetirado").value(1000.00))
				.andExpect(jsonPath("$.comisionCobrada").value(34.80))
				.andExpect(jsonPath("$.emitidoEn").value("2026-12-07T10:15:30Z"));

		ArgumentCaptor<SolicitudRetiro> solicitud = ArgumentCaptor.forClass(SolicitudRetiro.class);
		verify(ejecutarRetiro).ejecutar(solicitud.capture());
		assertThat(solicitud.getValue().cuentaId()).isEqualTo(cuentaId);
		assertThat(solicitud.getValue().monto()).isEqualByComparingTo("1000");
	}

	@ParameterizedTest
	@EnumSource(value = MotivoRechazo.class, names = { "SALDO_INSUFICIENTE", "LIMITE_DIARIO" })
	void unRetiroRechazadoResponde422ConElMotivo(MotivoRechazo motivo) throws Exception {
		when(ejecutarRetiro.ejecutar(any())).thenThrow(new RetiroRechazado(motivo));

		mockMvc.perform(postRetiro(UUID.randomUUID().toString(), "1000"))
				.andExpect(status().is(422))
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(422))
				.andExpect(jsonPath("$.motivo").value(motivo.name()));
	}

	@Test
	void unCuentaIdQueNoEsUuidResponde400() throws Exception {
		mockMvc.perform(postRetiro("no-es-un-uuid", "1000"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(ejecutarRetiro);
	}

	@Test
	void consultarMontosResponde200ConLaLista() throws Exception {
		UUID cuentaId = UUID.randomUUID();
		when(consultarMontos.consultar(cuentaId))
				.thenReturn(List.of(new BigDecimal("200"), new BigDecimal("400"), new BigDecimal("600")));

		mockMvc.perform(get("/api/retiros/montos").param("cuentaId", cuentaId.toString()))
				.andExpect(status().isOk())
				.andExpect(content().json("[200, 400, 600]", JsonCompareMode.STRICT));
	}

	@Test
	void retirarDeUnaCuentaInexistenteResponde404() throws Exception {
		UUID cuentaId = UUID.randomUUID();
		when(ejecutarRetiro.ejecutar(any())).thenThrow(new CuentaNoEncontrada(cuentaId));

		mockMvc.perform(postRetiro(cuentaId.toString(), "1000"))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.detail").value("Cuenta no encontrada: " + cuentaId));
	}

	@Test
	void montosDeUnaCuentaInexistenteResponde404() throws Exception {
		UUID cuentaId = UUID.randomUUID();
		when(consultarMontos.consultar(cuentaId)).thenThrow(new CuentaNoEncontrada(cuentaId));

		mockMvc.perform(get("/api/retiros/montos").param("cuentaId", cuentaId.toString()))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.detail").value("Cuenta no encontrada: " + cuentaId));
	}

	private static MockHttpServletRequestBuilder postRetiro(String cuentaId, String monto) {
		return post("/api/retiros")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"cuentaId": "%s", "monto": %s}
						""".formatted(cuentaId, monto));
	}
}
