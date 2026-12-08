package com.caj_app.retiros.dominio;

/**
 * Razón por la que se rechaza un retiro.
 */
public enum MotivoRechazo {
	SALDO_INSUFICIENTE,
	LIMITE_DIARIO,
	MONTO_NO_MULTIPLO_DE_200
}
