package com.caj_app.cuentas.api;

import java.math.BigDecimal;
import java.util.UUID;

public record ResumenCuenta(UUID cuentaId, boolean activa, BigDecimal saldo, BigDecimal retiradoHoy) {
}
