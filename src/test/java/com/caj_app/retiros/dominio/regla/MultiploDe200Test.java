package com.caj_app.retiros.dominio.regla;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.InstanceOfAssertFactories.type;

import java.math.BigDecimal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.caj_app.retiros.dominio.MotivoRechazo;
import com.caj_app.retiros.dominio.RetiroRechazado;

class MultiploDe200Test {

	private final ReglaRetiro multiploDe200 = new MultiploDe200();

	@ParameterizedTest
	@ValueSource(strings = { "200", "200.00", "400.00", "1000.00", "9000.00" })
	void permiteLosMultiplosDe200(String monto) {
		assertThatCode(() -> multiploDe200.validar(contexto(monto)))
				.doesNotThrowAnyException();
	}

	@ParameterizedTest
	@ValueSource(strings = { "100.00", "300.00", "500.00", "199.99", "200.01" })
	void rechazaLosDemasMontos(String monto) {
		assertThatThrownBy(() -> multiploDe200.validar(contexto(monto)))
				.asInstanceOf(type(RetiroRechazado.class))
				.extracting(RetiroRechazado::getMotivo)
				.isEqualTo(MotivoRechazo.MONTO_NO_MULTIPLO_DE_200);
	}

	private static ContextoRetiro contexto(String monto) {
		return new ContextoRetiro(new BigDecimal(monto), new BigDecimal("0.00"),
				new BigDecimal("100000.00"), new BigDecimal("34.80"));
	}
}
