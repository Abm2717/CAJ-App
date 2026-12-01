package com.caj_app.cajero.api;

/** Bitácora de auditoría: solo permite registrar. */
public interface Bitacora {

	void registrar(EventoBitacora evento);
}
