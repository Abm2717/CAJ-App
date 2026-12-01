package com.caj_app.retiros.aplicacion;

import java.math.BigDecimal;
import java.util.UUID;

public record SolicitudRetiro(UUID cuentaId, BigDecimal monto) {
}
