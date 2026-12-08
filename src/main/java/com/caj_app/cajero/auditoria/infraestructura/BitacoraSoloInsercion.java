package com.caj_app.cajero.auditoria.infraestructura;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.repository.Repository;

/**
 * Solo inserta y consulta: extiende {@link Repository} para no exponer borrado.
 */
public interface BitacoraSoloInsercion extends Repository<RegistroBitacoraEntidad, Long> {

	/**
	 * Guarda un registro de auditoría.
	 *
	 * @param registro registro que se guarda
	 * @return el registro guardado
	 */
	RegistroBitacoraEntidad save(RegistroBitacoraEntidad registro);

	/**
	 * Busca un registro por su identificador.
	 *
	 * @param id identificador del registro
	 * @return el registro, o vacío si no existe
	 */
	Optional<RegistroBitacoraEntidad> findById(Long id);

	/**
	 * Busca los registros de una operación.
	 *
	 * @param operacionId identificador de la operación
	 * @return los registros ordenados por identificador; vacía si no hay ninguno
	 */
	List<RegistroBitacoraEntidad> findByOperacionIdOrderById(UUID operacionId);

}
