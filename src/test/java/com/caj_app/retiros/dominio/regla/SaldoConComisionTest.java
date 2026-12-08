package com.caj_app.retiros.dominio.regla;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.InstanceOfAssertFactories.type;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.caj_app.retiros.dominio.MotivoRechazo;
import com.caj_app.retiros.dominio.RetiroRechazado;

class SaldoConComisionTest {

	private final ReglaRetiro saldoConComision = new SaldoConComision();

	@Test
	void permiteSiElSaldoCubreJustoElMontoYLaComision() {
		assertPermite("1034.80", "1000.00", "34.80");
	}

	@Test
	void rechazaSiFaltaUnCentavo() {
		assertRechaza("1034.79", "1000.00", "34.80");
	}

	@Test
	void rechazaSiElSaldoCubreElMontoPeroNoLaComision() {
		assertRechaza("1000.00", "1000.00", "34.80");
	}

	@Test
	void permiteSiElSaldoSobra() {
		assertPermite("5000.00", "200.00", "34.80");
	}

	private void assertPermite(String saldo, String monto, String comisionTotal) {
		assertThatCode(() -> saldoConComision.validar(contexto(saldo, monto, comisionTotal)))
				.doesNotThrowAnyException();
	}

	private void assertRechaza(String saldo, String monto, String comisionTotal) {
		assertThatThrownBy(() -> saldoConComision.validar(contexto(saldo, monto, comisionTotal)))
				.asInstanceOf(type(RetiroRechazado.class))
				.extracting(RetiroRechazado::getMotivo)
				.isEqualTo(MotivoRechazo.SALDO_INSUFICIENTE);
	}

	private static ContextoRetiro contexto(String saldo, String monto, String comisionTotal) {
		return new ContextoRetiro(new BigDecimal(monto), BigDecimal.ZERO, new BigDecimal(saldo),
				new BigDecimal(comisionTotal));
	}
}
