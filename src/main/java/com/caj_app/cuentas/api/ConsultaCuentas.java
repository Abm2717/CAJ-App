package com.caj_app.cuentas.api;

import java.util.UUID;

/** Lectura de cuentas sin bloqueo. */
public interface ConsultaCuentas {

	ResumenCuenta consultar(UUID cuentaId);
}
