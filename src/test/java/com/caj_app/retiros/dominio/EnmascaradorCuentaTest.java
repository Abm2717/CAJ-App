package com.caj_app.retiros.dominio;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EnmascaradorCuentaTest {

	@Test
	void muestraSoloLosUltimosCuatroDigitos() {
		assertThat(EnmascaradorCuenta.enmascarar("1234")).isEqualTo("****1234");
	}
}
