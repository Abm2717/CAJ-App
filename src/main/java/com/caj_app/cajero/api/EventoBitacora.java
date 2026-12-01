package com.caj_app.cajero.api;

import java.math.BigDecimal;
import java.util.UUID;

public record EventoBitacora(TipoEvento tipo, Resultado resultado, String motivo, BigDecimal monto, UUID cuentaId) {
}
