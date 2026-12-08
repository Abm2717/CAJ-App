package com.caj_app.retiros.infraestructura.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.caj_app.cuentas.api.CuentaNoEncontrada;
import com.caj_app.retiros.dominio.MontoInvalido;
import com.caj_app.retiros.dominio.RetiroRechazado;

/**
 * Traduce las excepciones de retiros a respuestas {@link ProblemDetail}.
 */
@RestControllerAdvice
public class ManejadorErrores {

	/**
	 * Convierte un retiro rechazado en una respuesta {@code 422} cuya propiedad
	 * {@code motivo} indica la regla que no se cumplió.
	 *
	 * @param rechazo excepción lanzada por una regla de retiro
	 * @return el detalle del problema que se envía al cliente
	 */
	@ExceptionHandler(RetiroRechazado.class)
	public ProblemDetail retiroRechazado(RetiroRechazado rechazo) {
		ProblemDetail problema = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_CONTENT);
		problema.setProperty("motivo", rechazo.getMotivo());
		return problema;
	}

	/**
	 * Convierte una cuenta inexistente en una respuesta {@code 404} cuyo {@code detail}
	 * incluye el identificador buscado.
	 *
	 * @param excepcion excepción lanzada al consultar la cuenta
	 * @return el detalle del problema que se envía al cliente
	 */
	@ExceptionHandler(CuentaNoEncontrada.class)
	public ProblemDetail cuentaNoEncontrada(CuentaNoEncontrada excepcion) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, excepcion.getMessage());
	}

	/**
	 * Convierte un monto nulo o que no es mayor que cero en una respuesta {@code 400}.
	 *
	 * @param excepcion excepción lanzada al validar el monto
	 * @return el detalle del problema que se envía al cliente
	 */
	@ExceptionHandler(MontoInvalido.class)
	public ProblemDetail montoInvalido(MontoInvalido excepcion) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, excepcion.getMessage());
	}
}
