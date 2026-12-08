package com.caj_app.retiros.aplicacion;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import com.caj_app.cuentas.api.ConsultaCuentas;
import com.caj_app.cuentas.api.ResumenCuenta;

class ConsultarMontosTest {

	@Test
	void elSaldoDebeCubrirElMontoYLaComision() {
		assertMontos(consultar("1000.00", "0"), montos(200, 400, 600, 800));
	}

	@Test
	void noOfreceMasDeLoQueQuedaDelLimiteDiario() {
		assertMontos(consultar("100000.00", "8200"), montos(200, 400, 600, 800));
	}

	@Test
	void ofreceDe200A6000DeDoscientosEnDoscientos() {
		List<BigDecimal> todos = IntStream.rangeClosed(1, 30)
				.mapToObj(paso -> BigDecimal.valueOf(paso * 200L))
				.toList();

		assertMontos(consultar("100000.00", "0"), todos);
	}

	@Test
	void noOfreceMontosSiElSaldoNoAlcanzaParaNinguno() {
		assertThat(consultar("100.00", "0")).isEmpty();
	}

	private static List<BigDecimal> consultar(String saldo, String retiradoHoy) {
		ConsultaCuentas consultaCuentas = id -> new ResumenCuenta(id, true, new BigDecimal(saldo),
				new BigDecimal(retiradoHoy), null, null);
		return new ConsultarMontos(consultaCuentas).consultar(UUID.randomUUID());
	}

	private static List<BigDecimal> montos(long... valores) {
		return Arrays.stream(valores).mapToObj(BigDecimal::valueOf).toList();
	}

	/** Compara por valor (200 es igual a 200.00) y exige el mismo orden. */
	private static void assertMontos(List<BigDecimal> obtenidos, List<BigDecimal> esperados) {
		assertThat(obtenidos)
				.usingElementComparator(BigDecimal::compareTo)
				.containsExactlyElementsOf(esperados);
	}
}
