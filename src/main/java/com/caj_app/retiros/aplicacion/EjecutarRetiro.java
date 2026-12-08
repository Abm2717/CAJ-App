package com.caj_app.retiros.aplicacion;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.UUID;

import com.caj_app.cajero.api.Bitacora;
import com.caj_app.cajero.api.EfectivoCajero;
import com.caj_app.cajero.api.EventoBitacora;
import com.caj_app.cajero.api.Resultado;
import com.caj_app.cajero.api.TipoEvento;
import com.caj_app.cuentas.api.Concepto;
import com.caj_app.cuentas.api.ConsultaCuentas;
import com.caj_app.cuentas.api.OperacionesCuenta;
import com.caj_app.cuentas.api.ResumenCuenta;
import com.caj_app.retiros.dominio.EnmascaradorCuenta;
import com.caj_app.retiros.dominio.Recibo;
import com.caj_app.retiros.dominio.RetiroNoEntregado;
import com.caj_app.retiros.dominio.RetiroRechazado;
import com.caj_app.retiros.dominio.puerto.Dispensador;
import com.caj_app.retiros.dominio.puerto.GeneradorFolio;
import com.caj_app.retiros.dominio.puerto.ResultadoDispensacion;
import com.caj_app.retiros.dominio.regla.ContextoRetiro;

/**
 * Orquesta el caso de uso "Retirar efectivo". Aún no usa transacciones, no es idempotente y
 * no recupera retiros que quedaron a medias.
 */
public class EjecutarRetiro {

	private final ConsultaCuentas consultaCuentas;
	private final OperacionesCuenta operacionesCuenta;
	private final EfectivoCajero efectivoCajero;
	private final Bitacora bitacora;
	private final Dispensador dispensador;
	private final GeneradorFolio generadorFolio;
	private final Clock reloj;
	private final ParametrosRetiro parametros = ParametrosRetiro.porDefecto();

	/**
	 * Crea el caso de uso con sus colaboradores.
	 *
	 * @param consultaCuentas acceso de lectura a las cuentas
	 * @param operacionesCuenta cargos y reversos sobre las cuentas
	 * @param efectivoCajero reserva y entrega de billetes
	 * @param bitacora registro de auditoría
	 * @param dispensador puerto hacia el dispensador de efectivo
	 * @param generadorFolio folios de los recibos
	 * @param reloj reloj con el que se fecha el recibo
	 */
	public EjecutarRetiro(ConsultaCuentas consultaCuentas, OperacionesCuenta operacionesCuenta,
			EfectivoCajero efectivoCajero, Bitacora bitacora, Dispensador dispensador,
			GeneradorFolio generadorFolio, Clock reloj) {
		this.consultaCuentas = consultaCuentas;
		this.operacionesCuenta = operacionesCuenta;
		this.efectivoCajero = efectivoCajero;
		this.bitacora = bitacora;
		this.dispensador = dispensador;
		this.generadorFolio = generadorFolio;
		this.reloj = reloj;
	}

	/**
	 * Valida la solicitud contra las reglas de retiro. Si alguna no se cumple, registra el
	 * intento rechazado en la bitácora y propaga el rechazo sin aplicar ningún cargo.
	 * <p>
	 * Si se cumplen, reserva el efectivo, carga el retiro y la comisión, registra el cargo en
	 * la bitácora y ordena la dispensación. El identificador del retiro es también el de la
	 * operación en cuentas, cajero y dispensador.
	 * <ul>
	 * <li>Con éxito, confirma la entrega, registra el retiro completado y emite el recibo.</li>
	 * <li>Con falla, abona el reverso del retiro y de la comisión, libera la reserva, registra
	 * la reversión y lanza {@link RetiroNoEntregado}.</li>
	 * <li>La entrega parcial o sin respuesta aún no está soportada: el cargo y la reserva
	 * quedan como están.</li>
	 * </ul>
	 * Las excepciones de los colaboradores se propagan sin deshacer los pasos anteriores; por
	 * ejemplo, si un cargo falla, la reserva queda sin liberar.
	 *
	 * @param solicitud cuenta y monto a retirar
	 * @return el recibo del retiro
	 * @throws com.caj_app.retiros.dominio.RetiroRechazado si el retiro no cumple una regla
	 * @throws com.caj_app.cuentas.api.CuentaNoEncontrada si la cuenta no existe
	 * @throws RetiroNoEntregado si el dispensador falla y el cargo se revierte
	 * @throws IllegalStateException si la entrega es parcial o el dispensador no responde
	 */
	public Recibo ejecutar(SolicitudRetiro solicitud) {
		ResumenCuenta cuenta = validarReglas(solicitud);
		UUID retiroId = UUID.randomUUID();
		BigDecimal comision = parametros.politicaComision().calcular(solicitud.monto()).total();
		efectivoCajero.reservar(retiroId, solicitud.monto());
		operacionesCuenta.cargar(solicitud.cuentaId(), retiroId, Concepto.RETIRO, solicitud.monto());
		operacionesCuenta.cargar(solicitud.cuentaId(), retiroId, Concepto.COMISION, comision);
		bitacora.registrar(new EventoBitacora(TipoEvento.CARGO_APLICADO, Resultado.EN_CURSO, null,
				solicitud.monto(), solicitud.cuentaId()));
		ResultadoDispensacion resultado = dispensador.dispensar(retiroId, solicitud.monto());
		if (resultado == ResultadoDispensacion.FALLA) {
			revertir(solicitud, retiroId, comision);
			throw new RetiroNoEntregado(retiroId);
		}
		if (resultado != ResultadoDispensacion.EXITO) {
			throw new IllegalStateException("Resultado de dispensación aún no soportado: " + resultado);
		}
		efectivoCajero.confirmarEntrega(retiroId);
		bitacora.registrar(new EventoBitacora(TipoEvento.RETIRO_COMPLETADO, Resultado.EXITOSO, null,
				solicitud.monto(), solicitud.cuentaId()));
		return new Recibo(retiroId, generadorFolio.siguiente(), EnmascaradorCuenta.enmascarar(cuenta.ultimos4()),
				cuenta.nombreTitular(), solicitud.monto(), comision, reloj.instant());
	}

	private void revertir(SolicitudRetiro solicitud, UUID retiroId, BigDecimal comision) {
		operacionesCuenta.abonarReverso(solicitud.cuentaId(), retiroId, Concepto.RETIRO, solicitud.monto());
		operacionesCuenta.abonarReverso(solicitud.cuentaId(), retiroId, Concepto.COMISION, comision);
		efectivoCajero.liberar(retiroId);
		bitacora.registrar(new EventoBitacora(TipoEvento.RETIRO_REVERTIDO, Resultado.REVERTIDO,
				ResultadoDispensacion.FALLA.name(), solicitud.monto(), solicitud.cuentaId()));
	}

	private ResumenCuenta validarReglas(SolicitudRetiro solicitud) {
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
		return cuenta;
	}
}
