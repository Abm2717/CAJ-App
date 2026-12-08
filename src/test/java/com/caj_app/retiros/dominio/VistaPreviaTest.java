package com.caj_app.retiros.dominio;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VistaPreviaTest {

	private static final Comision COMISION = new Comision(new BigDecimal("30.00"), new BigDecimal("4.80"),
			new BigDecimal("34.80"));

	@ParameterizedTest
	@CsvSource({
			"5000.00, 1000.00, 3965.20",
			"1034.80, 1000, 0.00",
			"6000.00, 5000, 965.20"
	})
	void elSaldoResultanteDescuentaElMontoYLaComision(BigDecimal saldo, BigDecimal monto, BigDecimal resultante) {
		VistaPrevia vista = VistaPrevia.calcular(monto, COMISION, saldo);

		assertThat(vista.saldoResultante()).isEqualByComparingTo(resultante);
		assertThat(vista.saldoActual()).isEqualByComparingTo(saldo);
		assertThat(vista.comision()).isEqualTo(COMISION);
	}

	@Test
	void losImportesQuedanConDosDecimales() {
		VistaPrevia vista = VistaPrevia.calcular(new BigDecimal("1000"), COMISION, new BigDecimal("5000.00"));

		assertThat(vista.saldoResultante().scale()).isEqualTo(2);
		assertThat(vista.monto().scale()).isEqualTo(2);
	}
}
