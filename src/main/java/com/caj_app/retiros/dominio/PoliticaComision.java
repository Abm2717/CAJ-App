package com.caj_app.retiros.dominio;

import java.math.BigDecimal;

public interface PoliticaComision {

	Comision calcular(BigDecimal monto);
}
