package com.caj_app.retiros.dominio;

/**
 * El retiro no cumple una regla y no se aplica ningún cargo.
 */
public class RetiroRechazado extends RuntimeException {

	private final MotivoRechazo motivo;

	/**
	 * Crea el rechazo.
	 *
	 * @param motivo regla que no se cumplió
	 */
	public RetiroRechazado(MotivoRechazo motivo) {
		super("Retiro rechazado: " + motivo);
		this.motivo = motivo;
	}

	/**
	 * Indica por qué se rechazó el retiro.
	 *
	 * @return el motivo del rechazo
	 */
	public MotivoRechazo getMotivo() {
		return motivo;
	}
}
