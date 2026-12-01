package com.caj_app.retiros.dominio;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ComisionFijaConIvaTest {

	private final PoliticaComision porDefecto = politica("30.00", "0.16");

	@Test
	void conBase30EIva16ElTotalEs34con80() {
		Comision comision = porDefecto.calcular(new BigDecimal("200.00"));

		assertThat(comision.base()).isEqualByComparingTo("30.00");
		assertThat(comision.iva()).isEqualByComparingTo("4.80");
		assertThat(comision.total()).isEqualByComparingTo("34.80");
	}

	@Test
	void elMontoRetiradoNoCambiaLaComision() {
		Comision retiroChico = porDefecto.calcular(new BigDecimal("200.00"));
		Comision retiroGrande = porDefecto.calcular(new BigDecimal("6000.00"));

		assertThat(retiroGrande.base()).isEqualByComparingTo(retiroChico.base());
		assertThat(retiroGrande.iva()).isEqualByComparingTo(retiroChico.iva());
		assertThat(retiroGrande.total()).isEqualByComparingTo(retiroChico.total());
	}

	@Test
	void usaLaBaseConfigurada() {
		Comision comision = politica("50.00", "0.16").calcular(new BigDecimal("200.00"));

		assertThat(comision.base()).isEqualByComparingTo("50.00");
		assertThat(comision.iva()).isEqualByComparingTo("8.00");
		assertThat(comision.total()).isEqualByComparingTo("58.00");
	}

	@ParameterizedTest(name = "base {0}, tasa de IVA {1}")
	@CsvSource({
			"30,      0.16",
			"30.0,    0.16",
			"30.00,   0.16",
			"50.0000, 0.1600"
	})
	void losImportesSiempreTienenEscala2(String base, String tasaIva) {
		Comision comision = politica(base, tasaIva).calcular(new BigDecimal("200"));

		assertThat(comision.base().scale()).as("escala de la base").isEqualTo(2);
		assertThat(comision.iva().scale()).as("escala del IVA").isEqualTo(2);
		assertThat(comision.total().scale()).as("escala del total").isEqualTo(2);
	}

	private static PoliticaComision politica(String base, String tasaIva) {
		return new ComisionFijaConIva(new BigDecimal(base), new BigDecimal(tasaIva));
	}
}
