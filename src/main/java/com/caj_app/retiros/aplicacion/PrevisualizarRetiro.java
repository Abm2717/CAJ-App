package com.caj_app.retiros.aplicacion;

import java.math.BigDecimal;
import java.util.UUID;

import com.caj_app.cuentas.api.ConsultaCuentas;
import com.caj_app.cuentas.api.ResumenCuenta;
import com.caj_app.retiros.dominio.Comision;
import com.caj_app.retiros.dominio.MontoInvalido;
import com.caj_app.retiros.dominio.VistaPrevia;
import com.caj_app.retiros.dominio.regla.ContextoRetiro;

/**
 * Caso de uso que informa la comisión y el saldo que dejaría un retiro, sin hacerlo.
 * Solo consulta: no mueve dinero, no bloquea la cuenta y no registra los rechazos.
 * <p>
 * Aplica las mismas reglas que el retiro, pero no revisa si la cuenta está activa, el
 * efectivo disponible en el cajero ni un máximo por operación. Por eso una vista previa
 * aceptada no garantiza que el retiro se pueda completar.
 */
public class PrevisualizarRetiro {

	private final ConsultaCuentas consultaCuentas;
	private final ParametrosRetiro parametros = ParametrosRetiro.porDefecto();

	/**
	 * Crea el caso de uso.
	 *
	 * @param consultaCuentas acceso de lectura a las cuentas
	 */
	public PrevisualizarRetiro(ConsultaCuentas consultaCuentas) {
		this.consultaCuentas = consultaCuentas;
	}

	/**
	 * Valida el monto, consulta la cuenta y aplica las reglas de retiro en orden.
	 *
	 * @param cuentaId identificador de la cuenta
	 * @param monto efectivo que se quiere retirar, sin comisión
	 * @return la comisión y el saldo que quedaría
	 * @throws MontoInvalido si el monto es {@code null} o no es mayor que cero; en ese caso
	 *         no se consulta la cuenta
	 * @throws com.caj_app.cuentas.api.CuentaNoEncontrada si la cuenta no existe
	 * @throws com.caj_app.retiros.dominio.RetiroRechazado con el motivo de la primera regla
	 *         que no se cumple
	 */
	public VistaPrevia previsualizar(UUID cuentaId, BigDecimal monto) {
		if (monto == null || monto.signum() <= 0) {
			throw new MontoInvalido(monto);
		}
		ResumenCuenta cuenta = consultaCuentas.consultar(cuentaId);
		Comision comision = parametros.politicaComision().calcular(monto);
		ContextoRetiro contexto = new ContextoRetiro(monto, cuenta.retiradoHoy(), cuenta.saldo(), comision.total());
		parametros.reglas().forEach(regla -> regla.validar(contexto));
		return VistaPrevia.calcular(monto, comision, cuenta.saldo());
	}
}
