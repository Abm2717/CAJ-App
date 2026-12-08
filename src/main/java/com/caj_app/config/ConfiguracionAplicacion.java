package com.caj_app.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.caj_app.cajero.api.Bitacora;
import com.caj_app.cajero.api.EfectivoCajero;
import com.caj_app.cajero.auditoria.aplicacion.ServicioBitacora;
import com.caj_app.cajero.auditoria.infraestructura.BitacoraSoloInsercion;
import com.caj_app.cajero.efectivo.aplicacion.ServicioEfectivo;
import com.caj_app.cuentas.api.ConsultaCuentas;
import com.caj_app.cuentas.api.OperacionesCuenta;
import com.caj_app.cuentas.aplicacion.ServicioCuentas;
import com.caj_app.cajero.efectivo.infraestructura.CajeroJpaRepositorio;
import com.caj_app.cajero.efectivo.infraestructura.InventarioBilleteJpaRepositorio;
import com.caj_app.cajero.efectivo.infraestructura.ReservaEfectivoJpaRepositorio;
import com.caj_app.cuentas.infraestructura.persistencia.ClienteJpaRepositorio;
import com.caj_app.cuentas.infraestructura.persistencia.CuentaJpaRepositorio;
import com.caj_app.cuentas.infraestructura.persistencia.MovimientoCuentaJpaRepositorio;
import com.caj_app.retiros.aplicacion.ConsultarMontos;
import com.caj_app.retiros.aplicacion.EjecutarRetiro;
import com.caj_app.retiros.aplicacion.PrevisualizarRetiro;
import com.caj_app.retiros.dominio.puerto.Dispensador;
import com.caj_app.retiros.dominio.puerto.GeneradorFolio;
import com.caj_app.retiros.infraestructura.dispensador.DispensadorSimulado;
import com.caj_app.retiros.infraestructura.persistencia.GeneradorFolioSecuencial;

/**
 * Une las clases de los módulos, que no llevan anotaciones de Spring. El reloj de la
 * aplicación usa la zona horaria {@code America/Hermosillo}.
 */
@Configuration
public class ConfiguracionAplicacion {

	@Bean
	Clock reloj() {
		return Clock.system(ZoneId.of("America/Hermosillo"));
	}

	@Bean
	ServicioCuentas servicioCuentas(CuentaJpaRepositorio cuentas, MovimientoCuentaJpaRepositorio movimientos,
			ClienteJpaRepositorio clientes, Clock reloj) {
		return new ServicioCuentas(cuentas, movimientos, clientes, reloj);
	}

	@Bean
	ServicioBitacora servicioBitacora(BitacoraSoloInsercion repositorio, Clock reloj) {
		return new ServicioBitacora(repositorio, reloj);
	}

	@Bean
	ServicioEfectivo servicioEfectivo(CajeroJpaRepositorio cajeros, InventarioBilleteJpaRepositorio inventario,
			ReservaEfectivoJpaRepositorio reservas, Clock reloj) {
		return new ServicioEfectivo(cajeros, inventario, reservas, reloj);
	}

	@Bean
	DispensadorSimulado dispensadorSimulado() {
		return new DispensadorSimulado();
	}

	@Bean
	GeneradorFolioSecuencial generadorFolio() {
		return new GeneradorFolioSecuencial();
	}

	@Bean
	EjecutarRetiro ejecutarRetiro(ConsultaCuentas consultaCuentas, OperacionesCuenta operacionesCuenta,
			EfectivoCajero efectivoCajero, Bitacora bitacora, Dispensador dispensador, GeneradorFolio generadorFolio,
			Clock reloj) {
		return new EjecutarRetiro(consultaCuentas, operacionesCuenta, efectivoCajero, bitacora, dispensador,
				generadorFolio, reloj);
	}

	@Bean
	ConsultarMontos consultarMontos(ConsultaCuentas consultaCuentas) {
		return new ConsultarMontos(consultaCuentas);
	}

	@Bean
	PrevisualizarRetiro previsualizarRetiro(ConsultaCuentas consultaCuentas) {
		return new PrevisualizarRetiro(consultaCuentas);
	}
}
