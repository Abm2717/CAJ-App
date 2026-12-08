package com.caj_app.cuentas.infraestructura.persistencia;

import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

/**
 * Acceso a las cuentas.
 */
public interface CuentaJpaRepositorio extends JpaRepository<CuentaEntidad, UUID> {

	/**
	 * Busca una cuenta y la bloquea para escritura hasta que termine la transacción.
	 *
	 * @param id identificador de la cuenta
	 * @return la cuenta, si existe
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select c from CuentaEntidad c where c.id = :id")
	Optional<CuentaEntidad> buscarParaActualizar(UUID id);

}
