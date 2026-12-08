package com.caj_app.retiros.aplicacion;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import com.caj_app.cuentas.api.ConsultaCuentas;
import com.caj_app.cuentas.api.ResumenCuenta;
import com.caj_app.retiros.dominio.RetiroRechazado;
import com.caj_app.retiros.dominio.regla.ContextoRetiro;

/**
 * Caso de uso que calcula los montos que la cuenta podría retirar en este momento.
 * Solo consulta, no mueve dinero.
 */
public class ConsultarMontos {

	private final ConsultaCuentas consultaCuentas;
	private final ParametrosRetiro parametros = ParametrosRetiro.porDefecto();

	/**
	 * Crea el caso de uso.
	 *
	 * @param consultaCuentas acceso de lectura a las cuentas
	 */
	public ConsultarMontos(ConsultaCuentas consultaCuentas) {
		this.consultaCuentas = consultaCuentas;
	}

	/**
	 * Evalúa los múltiplos de 200, desde 200 hasta 6000, y conserva los que cumplen todas
	 * las reglas de retiro (saldo con comisión y límite diario). No revisa si la cuenta está
	 * activa ni los billetes disponibles en el cajero.
	 *
	 * @param cuentaId identificador de la cuenta
	 * @return los montos permitidos de menor a mayor; vacía si no se permite ninguno
	 * @throws com.caj_app.cuentas.api.CuentaNoEncontrada si la cuenta no existe
	 */
	public List<BigDecimal> consultar(UUID cuentaId) {
		ResumenCuenta cuenta = consultaCuentas.consultar(cuentaId);
		return IntStream.iterate(200, monto -> monto <= 6000, monto -> monto + 200)
				.mapToObj(BigDecimal::valueOf)
				.filter(monto -> cumpleReglas(monto, cuenta))
				.toList();
	}

	private boolean cumpleReglas(BigDecimal monto, ResumenCuenta cuenta) {
		ContextoRetiro contexto = new ContextoRetiro(monto, cuenta.retiradoHoy(), cuenta.saldo(),
				parametros.politicaComision().calcular(monto).total());
		try {
			parametros.reglas().forEach(regla -> regla.validar(contexto));
			return true;
		}
		catch (RetiroRechazado rechazo) {
			return false;
		}
	}
}
