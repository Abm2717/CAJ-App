package com.caj_app.retiros.aplicacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.caj_app.cuentas.api.ConsultaCuentas;
import com.caj_app.cuentas.api.CuentaNoEncontrada;
import com.caj_app.cuentas.api.ResumenCuenta;
import com.caj_app.retiros.dominio.MontoInvalido;
import com.caj_app.retiros.dominio.MotivoRechazo;
import com.caj_app.retiros.dominio.RetiroRechazado;
import com.caj_app.retiros.dominio.VistaPrevia;

class PrevisualizarRetiroTest {

	@Test
	void informaLaComisionYElSaldoResultante() {
		VistaPrevia vista = previsualizar("5000.00", "0", "1000");

		assertThat(vista.monto()).isEqualByComparingTo("1000");
		assertThat(vista.comision().base()).isEqualByComparingTo("30.00");
		assertThat(vista.comision().iva()).isEqualByComparingTo("4.80");
		assertThat(vista.comision().total()).isEqualByComparingTo("34.80");
		assertThat(vista.saldoActual()).isEqualByComparingTo("5000.00");
		assertThat(vista.saldoResultante()).isEqualByComparingTo("3965.20");
	}

	@ParameterizedTest
	@CsvSource({
			"1034.80, 0, 1000, 0.00",
			"100000.00, 8000.00, 1000, 98965.20"
	})
	void permiteLlegarAlSaldoCeroYAlLimiteDiario(String saldo, String retiradoHoy, String monto,
			BigDecimal resultante) {
		assertThat(previsualizar(saldo, retiradoHoy, monto).saldoResultante()).isEqualByComparingTo(resultante);
	}

	@ParameterizedTest
	@CsvSource({
			"1034.79, 0, 1000, SALDO_INSUFICIENTE",
			"1000.00, 0, 1000, SALDO_INSUFICIENTE",
			"100000.00, 8200.00, 1000, LIMITE_DIARIO",
			"500.00, 8200.00, 1000, SALDO_INSUFICIENTE",
			"100000.00, 0, 300, MONTO_NO_MULTIPLO_DE_200"
	})
	void rechazaConElPrimerMotivoQueNoSeCumple(String saldo, String retiradoHoy, String monto,
			MotivoRechazo motivo) {
		assertThatExceptionOfType(RetiroRechazado.class)
				.isThrownBy(() -> previsualizar(saldo, retiradoHoy, monto))
				.satisfies(rechazo -> assertThat(rechazo.getMotivo()).isEqualTo(motivo));
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = { "0", "-200" })
	void unMontoNuloOQueNoEsPositivoEsInvalidoYNoConsultaLaCuenta(BigDecimal monto) {
		ConsultaCuentas consultaCuentas = id -> {
			throw new AssertionError("No se debe consultar la cuenta");
		};

		assertThatExceptionOfType(MontoInvalido.class)
				.isThrownBy(() -> new PrevisualizarRetiro(consultaCuentas).previsualizar(UUID.randomUUID(), monto));
	}

	@Test
	void unaCuentaInexistentePropagaCuentaNoEncontrada() {
		ConsultaCuentas consultaCuentas = id -> {
			throw new CuentaNoEncontrada(id);
		};

		assertThatExceptionOfType(CuentaNoEncontrada.class)
				.isThrownBy(() -> new PrevisualizarRetiro(consultaCuentas).previsualizar(UUID.randomUUID(),
						new BigDecimal("1000")));
	}

	private static VistaPrevia previsualizar(String saldo, String retiradoHoy, String monto) {
		ConsultaCuentas consultaCuentas = id -> new ResumenCuenta(id, true, new BigDecimal(saldo),
				new BigDecimal(retiradoHoy), null, null);
		return new PrevisualizarRetiro(consultaCuentas).previsualizar(UUID.randomUUID(), new BigDecimal(monto));
	}
}
