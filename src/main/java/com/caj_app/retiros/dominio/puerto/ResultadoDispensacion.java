package com.caj_app.retiros.dominio.puerto;

/** Respuesta del dispensador a una orden de entrega de efectivo. */
public enum ResultadoDispensacion {
	/** Salió todo el efectivo pedido. */
	EXITO,
	/** No salió efectivo. */
	FALLA,
	/** Salió solo una parte del efectivo. */
	PARCIAL,
	/** El dispensador no respondió, así que no se sabe qué salió. */
	SIN_RESPUESTA
}
