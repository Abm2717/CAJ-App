package com.caj_app.retiros.infraestructura.web;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.caj_app.retiros.aplicacion.ConsultarMontos;
import com.caj_app.retiros.aplicacion.EjecutarRetiro;
import com.caj_app.retiros.aplicacion.SolicitudRetiro;
import com.caj_app.retiros.dominio.Recibo;

/**
 * API REST de retiros, publicada bajo {@code /api/retiros}.
 * Solo recibe las solicitudes HTTP y las delega a los casos de uso.
 */
@RestController
@RequestMapping("/api/retiros")
public class RetiroController {

	private final EjecutarRetiro ejecutarRetiro;
	private final ConsultarMontos consultarMontos;

	/**
	 * Crea el controlador con los casos de uso que atiende.
	 *
	 * @param ejecutarRetiro caso de uso que realiza un retiro
	 * @param consultarMontos caso de uso que lista los montos disponibles
	 */
	public RetiroController(EjecutarRetiro ejecutarRetiro, ConsultarMontos consultarMontos) {
		this.ejecutarRetiro = ejecutarRetiro;
		this.consultarMontos = consultarMontos;
	}

	/**
	 * Atiende {@code POST /api/retiros}: solicita un retiro de efectivo.
	 * Si el retiro se completa responde {@code 201 Created}.
	 * <p>
	 * Las operaciones reales de cuentas, cajero y dispensador aún no están implementadas, así
	 * que en la aplicación una solicitud que cumple las reglas termina en
	 * {@link UnsupportedOperationException}. {@link ManejadorErrores} todavía no traduce
	 * {@link com.caj_app.retiros.dominio.RetiroNoEntregado}.
	 *
	 * @param solicitud cuenta y monto a retirar, leídos del cuerpo de la petición
	 * @return el recibo del retiro
	 * @throws com.caj_app.retiros.dominio.RetiroRechazado si el retiro no cumple una regla;
	 *         {@link ManejadorErrores} la convierte en una respuesta {@code 422}
	 * @throws com.caj_app.cuentas.api.CuentaNoEncontrada si la cuenta no existe;
	 *         {@link ManejadorErrores} la convierte en una respuesta {@code 404}
	 * @throws com.caj_app.retiros.dominio.RetiroNoEntregado si el dispensador falla y el cargo
	 *         se revierte
	 * @throws IllegalStateException si la entrega es parcial o el dispensador no responde
	 * @throws UnsupportedOperationException mientras falte la persistencia, si la solicitud
	 *         cumple todas las reglas
	 */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Recibo retirar(@RequestBody SolicitudRetiro solicitud) {
		return ejecutarRetiro.ejecutar(solicitud);
	}

	/**
	 * Atiende {@code GET /api/retiros/montos}: lista los montos que la cuenta puede retirar
	 * en este momento.
	 *
	 * @param cuentaId identificador de la cuenta, recibido como parámetro de la consulta
	 * @return los montos permitidos de menor a mayor; vacía si no se permite ninguno
	 * @throws com.caj_app.cuentas.api.CuentaNoEncontrada si la cuenta no existe;
	 *         {@link ManejadorErrores} la convierte en una respuesta {@code 404}
	 */
	@GetMapping("/montos")
	public List<BigDecimal> montos(@RequestParam UUID cuentaId) {
		return consultarMontos.consultar(cuentaId);
	}
}
