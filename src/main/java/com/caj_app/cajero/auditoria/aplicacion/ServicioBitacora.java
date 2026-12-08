package com.caj_app.cajero.auditoria.aplicacion;

import java.time.Clock;

import com.caj_app.cajero.api.Bitacora;
import com.caj_app.cajero.api.EventoBitacora;
import com.caj_app.cajero.auditoria.infraestructura.BitacoraSoloInsercion;
import com.caj_app.cajero.auditoria.infraestructura.RegistroBitacoraEntidad;

/**
 * Registra cada evento de auditoría como una fila nueva.
 */
public class ServicioBitacora implements Bitacora {

	private final BitacoraSoloInsercion repositorio;
	private final Clock reloj;

	/**
	 * Crea el servicio.
	 *
	 * @param repositorio almacén de registros que no permite borrar
	 * @param reloj reloj con el que se fecha cada registro
	 */
	public ServicioBitacora(BitacoraSoloInsercion repositorio, Clock reloj) {
		this.repositorio = repositorio;
		this.reloj = reloj;
	}

	/**
	 * Guarda el evento con la hora actual del reloj. Los datos que el evento no incluye
	 * (operación, clave de idempotencia, cajero, comisión, detalle y correlación) quedan nulos.
	 *
	 * @param evento evento que se registra
	 */
	@Override
	public void registrar(EventoBitacora evento) {
		repositorio.save(new RegistroBitacoraEntidad(reloj.instant(), evento.tipo(), evento.resultado(),
				null, // operacionId
				null, // claveIdempotencia
				evento.cuentaId(),
				null, // cajeroId
				evento.monto(),
				null, // comision
				evento.motivo(),
				null, // detalle
				null)); // correlacionId
	}
}
