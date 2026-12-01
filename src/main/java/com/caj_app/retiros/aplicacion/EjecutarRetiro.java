package com.caj_app.retiros.aplicacion;

import java.math.BigDecimal;

import com.caj_app.cajero.api.Bitacora;
import com.caj_app.cajero.api.EfectivoCajero;
import com.caj_app.cajero.api.EventoBitacora;
import com.caj_app.cajero.api.Resultado;
import com.caj_app.cajero.api.TipoEvento;
import com.caj_app.cuentas.api.ConsultaCuentas;
import com.caj_app.cuentas.api.OperacionesCuenta;
import com.caj_app.retiros.dominio.ComisionFijaConIva;
import com.caj_app.retiros.dominio.MotivoRechazo;
import com.caj_app.retiros.dominio.PoliticaComision;
import com.caj_app.retiros.dominio.RetiroRechazado;
import com.caj_app.retiros.dominio.puerto.Dispensador;

/** Orquesta el caso de uso "Retirar efectivo". */
public class EjecutarRetiro {

	private final ConsultaCuentas consultaCuentas;
	private final OperacionesCuenta operacionesCuenta;
	private final EfectivoCajero efectivoCajero;
	private final Bitacora bitacora;
	private final Dispensador dispensador;
	// Valores del plan; pendiente de inyectarlos desde la configuración.
	private final PoliticaComision politicaComision = new ComisionFijaConIva(new BigDecimal("30.00"),
			new BigDecimal("0.16"));

	public EjecutarRetiro(ConsultaCuentas consultaCuentas, OperacionesCuenta operacionesCuenta,
			EfectivoCajero efectivoCajero, Bitacora bitacora, Dispensador dispensador) {
		this.consultaCuentas = consultaCuentas;
		this.operacionesCuenta = operacionesCuenta;
		this.efectivoCajero = efectivoCajero;
		this.bitacora = bitacora;
		this.dispensador = dispensador;
	}

	public void ejecutar(SolicitudRetiro solicitud) {
		BigDecimal saldo = consultaCuentas.consultar(solicitud.cuentaId()).saldo();
		BigDecimal comision = politicaComision.calcular(solicitud.monto()).total();
		if (saldo.compareTo(solicitud.monto().add(comision)) < 0) {
			rechazar(solicitud, MotivoRechazo.SALDO_INSUFICIENTE);
		}
		throw new UnsupportedOperationException("El retiro con saldo suficiente aún no está implementado");
	}

	private void rechazar(SolicitudRetiro solicitud, MotivoRechazo motivo) {
		bitacora.registrar(new EventoBitacora(TipoEvento.INTENTO_RECHAZADO, Resultado.RECHAZADO, motivo.name(),
				solicitud.monto(), solicitud.cuentaId()));
		throw new RetiroRechazado(motivo);
	}
}
