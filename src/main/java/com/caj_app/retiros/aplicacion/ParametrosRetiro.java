package com.caj_app.retiros.aplicacion;

import java.math.BigDecimal;
import java.util.List;

import com.caj_app.retiros.dominio.ComisionFijaConIva;
import com.caj_app.retiros.dominio.PoliticaComision;
import com.caj_app.retiros.dominio.regla.LimiteDiario;
import com.caj_app.retiros.dominio.regla.ReglaRetiro;
import com.caj_app.retiros.dominio.regla.SaldoConComision;

/**
 * Comisión y reglas que comparten los casos de uso de retiro.
 *
 * @param politicaComision forma de calcular la comisión de un retiro
 * @param reglas reglas que debe cumplir un retiro; se aplican en orden
 */
public record ParametrosRetiro(PoliticaComision politicaComision, List<ReglaRetiro> reglas) {

	// Valores del plan; pendiente de inyectarlos desde la configuración.
	/**
	 * Parámetros del plan: comisión fija de 30.00 más 16&nbsp;% de IVA, regla de saldo con
	 * comisión y límite diario de 9000.00.
	 *
	 * @return los parámetros por defecto
	 */
	public static ParametrosRetiro porDefecto() {
		return new ParametrosRetiro(
				new ComisionFijaConIva(new BigDecimal("30.00"), new BigDecimal("0.16")),
				List.of(new SaldoConComision(), new LimiteDiario(new BigDecimal("9000.00"))));
	}
}
