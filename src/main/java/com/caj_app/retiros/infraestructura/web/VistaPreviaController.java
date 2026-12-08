package com.caj_app.retiros.infraestructura.web;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.caj_app.retiros.aplicacion.PrevisualizarRetiro;
import com.caj_app.retiros.dominio.VistaPrevia;

/**
 * API REST de la vista previa de un retiro, publicada bajo {@code /api/retiros}.
 * Solo recibe las solicitudes HTTP y las delega al caso de uso.
 */
@RestController
@RequestMapping("/api/retiros")
public class VistaPreviaController {

	private final PrevisualizarRetiro previsualizarRetiro;

	/**
	 * Crea el controlador.
	 *
	 * @param previsualizarRetiro caso de uso que calcula la vista previa
	 */
	public VistaPreviaController(PrevisualizarRetiro previsualizarRetiro) {
		this.previsualizarRetiro = previsualizarRetiro;
	}

	/**
	 * Atiende {@code GET /api/retiros/vista-previa}: informa la comisión y el saldo que
	 * dejaría un retiro, sin mover dinero ni registrar nada. Responde {@code 400} si falta
	 * un parámetro, está vacío o está mal formado.
	 * <p>
	 * No revisa si la cuenta está activa, el efectivo disponible en el cajero ni un máximo
	 * por operación.
	 *
	 * @param cuentaId identificador de la cuenta, recibido como parámetro de la consulta
	 * @param monto efectivo que se quiere retirar, sin comisión
	 * @return la comisión y el saldo que quedaría
	 * @throws com.caj_app.retiros.dominio.MontoInvalido si el monto no es mayor que cero;
	 *         {@link ManejadorErrores} la convierte en una respuesta {@code 400}
	 * @throws com.caj_app.cuentas.api.CuentaNoEncontrada si la cuenta no existe;
	 *         {@link ManejadorErrores} la convierte en una respuesta {@code 404}
	 * @throws com.caj_app.retiros.dominio.RetiroRechazado si el retiro no cumple una regla;
	 *         {@link ManejadorErrores} la convierte en una respuesta {@code 422}
	 */
	@GetMapping("/vista-previa")
	public VistaPrevia vistaPrevia(@RequestParam UUID cuentaId, @RequestParam BigDecimal monto) {
		return previsualizarRetiro.previsualizar(cuentaId, monto);
	}
}
