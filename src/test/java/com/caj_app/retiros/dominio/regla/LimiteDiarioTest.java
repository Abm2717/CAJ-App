package com.caj_app.retiros.dominio.regla;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.InstanceOfAssertFactories.type;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.caj_app.retiros.dominio.MotivoRechazo;
import com.caj_app.retiros.dominio.RetiroRechazado;

class LimiteDiarioTest {

	private final ReglaRetiro limiteDiario = new LimiteDiario(new BigDecimal("9000.00"));

	/** La comisión no cuenta: si se sumara, este retiro pasaría del límite. */
	@Test
	void permiteLlegarJustoAlLimite() {
		assertPermite("8000.00", "1000.00");
	}

	@Test
	void rechazaSiLaSumaPasaDelLimite() {
		assertRechaza("8200.00", "1000.00");
	}

	@Test
	void permiteElPrimerRetiroDelDia() {
		assertPermite("0.00", "6000.00");
	}

	@Test
	void rechazaCualquierRetiroConElLimiteAgotado() {
		assertRechaza("9000.00", "200.00");
	}

	private void assertPermite(String retiradoHoy, String monto) {
		assertThatCode(() -> limiteDiario.validar(contexto(retiradoHoy, monto)))
				.doesNotThrowAnyException();
	}

	private void assertRechaza(String retiradoHoy, String monto) {
		assertThatThrownBy(() -> limiteDiario.validar(contexto(retiradoHoy, monto)))
				.asInstanceOf(type(RetiroRechazado.class))
				.extracting(RetiroRechazado::getMotivo)
				.isEqualTo(MotivoRechazo.LIMITE_DIARIO);
	}

	private static ContextoRetiro contexto(String retiradoHoy, String monto) {
		return new ContextoRetiro(new BigDecimal(monto), new BigDecimal(retiradoHoy),
				new BigDecimal("100000.00"), new BigDecimal("34.80"));
	}
}
