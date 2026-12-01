package com.caj_app.retiros.dominio;

import java.math.BigDecimal;

public record Comision(BigDecimal base, BigDecimal iva, BigDecimal total) {
}
