package com.aquitectura.spring.proyecto.proyecto_final.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aquitectura.spring.proyecto.proyecto_final.models.Empleado;

/**
 * Repositorio Spring Data JPA encargado del acceso a datos de la entidad {@link Empleado}
 * sobre la tabla {@code Empleados}.
 *
 * <p><b>Componente:</b> Capa de acceso a datos (Repositorio de empleados)</p>
 * <p><b>Dependencias:</b> Gestiona la entidad {@link Empleado} y se comunica con la base de
 * datos a través de Spring Data JPA / Hibernate.</p>
 * <p><b>Interfaces de salida (servicios provistos):</b> Hereda las operaciones CRUD estándar de
 * {@link JpaRepository} ({@code findAll}, {@code findById}, {@code save}, {@code existsById},
 * {@code deleteById}, {@code deleteAllById}) y define consultas derivadas por correo electrónico.</p>
 *
 * @author Reza Islas Mia Valentina
 * @author Rivera Manzanero Alessandra Anelisse
 * @author Sánchez Sánchez Cristian Uriel
 * 
 * @version 1.0
 */
@Repository
public interface EmpleadoRepository extends JpaRepository<Empleado, Integer> {

    /**
     * Verifica si ya existe un empleado registrado con el correo electrónico proporcionado.
     *
     * <p><b>Servicio implementado:</b> Validación de unicidad de correo previa al alta de un empleado en
     * {@link com.aquitectura.spring.proyecto.proyecto_final.controllers.MenuControlador#guardarEmpleado}.</p>
     *
     * @param correo correo electrónico a comprobar
     * @return {@code true} si ya existe un empleado con ese correo; {@code false} en caso contrario
     */
    boolean existsByCorreo(String correo);

    /**
     * Busca un empleado a partir de su dirección de correo electrónico única.
     *
     * <p><b>Servicio implementado:</b> Consulta por correo electrónico utilizada para validar que
     * el correo editado no pertenezca a otro registro en
     * {@link com.aquitectura.spring.proyecto.proyecto_final.controllers.MenuControlador#actualizarEmpleado}.</p>
     *
     * @param correo dirección de correo electrónico a buscar
     * @return un {@link Optional} con el {@link Empleado} encontrado, o vacío si no hay coincidencia
     */
    Optional<Empleado> findByCorreo(String correo);
}
