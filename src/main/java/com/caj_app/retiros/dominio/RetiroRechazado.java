package com.caj_app.retiros.dominio;

/** El retiro no cumple una regla y no se aplica ningún cargo. */
public class RetiroRechazado extends RuntimeException {

	private final MotivoRechazo motivo;

	public RetiroRechazado(MotivoRechazo motivo) {
		super("Retiro rechazado: " + motivo);
		this.motivo = motivo;
	}

	public MotivoRechazo getMotivo() {
		return motivo;
	}
}
