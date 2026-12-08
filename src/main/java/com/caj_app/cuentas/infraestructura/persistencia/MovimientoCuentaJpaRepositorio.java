package com.caj_app.cuentas.infraestructura.persistencia;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import com.caj_app.cuentas.dominio.TipoMovimiento;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Acceso a los movimientos de las cuentas.
 */
public interface MovimientoCuentaJpaRepositorio extends JpaRepository<MovimientoCuentaEntidad, UUID> {

	/**
	 * Suma los montos de los movimientos de un tipo en una fecha contable.
	 *
	 * @param cuentaId identificador de la cuenta
	 * @param tipo tipo de movimiento que se suma
	 * @param fecha fecha contable
	 * @return la suma de los montos; 0 si no hay movimientos
	 */
	@Query("""
			select coalesce(sum(m.monto), 0) from MovimientoCuentaEntidad m
			where m.cuentaId = :cuentaId and m.tipo = :tipo and m.fechaContable = :fecha""")
	BigDecimal sumarMontos(UUID cuentaId, TipoMovimiento tipo, LocalDate fecha);

	/**
	 * Busca el movimiento de una operación con un tipo dado.
	 *
	 * @param operacionId identificador de la operación
	 * @param tipo tipo de movimiento
	 * @return el movimiento, si existe
	 */
	Optional<MovimientoCuentaEntidad> findByOperacionIdAndTipo(UUID operacionId, TipoMovimiento tipo);

}
