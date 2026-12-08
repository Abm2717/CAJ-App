package com.caj_app.retiros.aplicacion;

import com.caj_app.cajero.api.Bitacora;
import com.caj_app.cajero.api.EfectivoCajero;
import com.caj_app.cajero.api.EventoBitacora;
import com.caj_app.cajero.api.Resultado;
import com.caj_app.cajero.api.TipoEvento;
import com.caj_app.cuentas.api.ConsultaCuentas;
import com.caj_app.cuentas.api.OperacionesCuenta;
import com.caj_app.cuentas.api.ResumenCuenta;
import com.caj_app.retiros.dominio.Recibo;
import com.caj_app.retiros.dominio.RetiroRechazado;
import com.caj_app.retiros.dominio.puerto.Dispensador;
import com.caj_app.retiros.dominio.regla.ContextoRetiro;

/**
 * Orquesta el caso de uso "Retirar efectivo".
 */
public class EjecutarRetiro {

	private final ConsultaCuentas consultaCuentas;
	private final OperacionesCuenta operacionesCuenta;
	private final EfectivoCajero efectivoCajero;
	private final Bitacora bitacora;
	private final Dispensador dispensador;
	private final ParametrosRetiro parametros = ParametrosRetiro.porDefecto();

	/**
	 * Crea el caso de uso con sus colaboradores.
	 *
	 * @param consultaCuentas acceso de lectura a las cuentas
	 * @param operacionesCuenta cargos y reversos sobre las cuentas
	 * @param efectivoCajero reserva y entrega de billetes
	 * @param bitacora registro de auditoría
	 * @param dispensador puerto hacia el dispensador de efectivo
	 */
	public EjecutarRetiro(ConsultaCuentas consultaCuentas, OperacionesCuenta operacionesCuenta,
			EfectivoCajero efectivoCajero, Bitacora bitacora, Dispensador dispensador) {
		this.consultaCuentas = consultaCuentas;
		this.operacionesCuenta = operacionesCuenta;
		this.efectivoCajero = efectivoCajero;
		this.bitacora = bitacora;
		this.dispensador = dispensador;
	}

	/**
	 * Valida la solicitud contra las reglas de retiro. Si alguna no se cumple, registra el
	 * intento rechazado en la bitácora y propaga el rechazo sin aplicar ningún cargo.
	 * <p>
	 * El cargo y la entrega del efectivo aún no están implementados, así que este método
	 * todavía no devuelve ningún recibo.
	 *
	 * @param solicitud cuenta y monto a retirar
	 * @return el recibo del retiro
	 * @throws com.caj_app.retiros.dominio.RetiroRechazado si el retiro no cumple una regla
	 * @throws com.caj_app.cuentas.api.CuentaNoEncontrada si la cuenta no existe
	 * @throws UnsupportedOperationException si la solicitud cumple todas las reglas
	 */
	public Recibo ejecutar(SolicitudRetiro solicitud) {
		validarReglas(solicitud);
		throw new UnsupportedOperationException("El retiro con saldo suficiente aún no está implementado");
	}

	private void validarReglas(SolicitudRetiro solicitud) {
		ResumenCuenta cuenta = consultaCuentas.consultar(solicitud.cuentaId());
		ContextoRetiro contexto = new ContextoRetiro(solicitud.monto(), cuenta.retiradoHoy(), cuenta.saldo(),
				parametros.politicaComision().calcular(solicitud.monto()).total());
		try {
			parametros.reglas().forEach(regla -> regla.validar(contexto));
		}
		catch (RetiroRechazado rechazo) {
			bitacora.registrar(new EventoBitacora(TipoEvento.INTENTO_RECHAZADO, Resultado.RECHAZADO,
					rechazo.getMotivo().name(), solicitud.monto(), solicitud.cuentaId()));
			throw rechazo;
		}
	}
}
