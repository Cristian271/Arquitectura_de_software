package com.aquitectura.spring.proyecto.proyecto_final.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aquitectura.spring.proyecto.proyecto_final.models.Credencial;

/**
 * Repositorio Spring Data JPA encargado del acceso a datos de la entidad {@link Credencial}
 * sobre la tabla {@code credenciales}.
 *
 * <p><b>Componente:</b> Capa de acceso a datos (Repositorio de credenciales).</p>
 * <p><b>Dependencias:</b> Gestiona la entidad {@link Credencial} y provee operaciones de
 * persistencia hacia la base de datos  mediante Spring Data JPA / Hibernate.</p>
 * <p><b>Interfaces de salida (servicios provistos):</b> Hereda las operaciones CRUD de
 * {@link JpaRepository} y expone consultas derivadas para autenticación y verificación
 * de existencia de usuarios.</p>
 *
 * @author Reza Islas Mia Valentina
 * @author Rivera Manzanero Alessandra Anelisse
 * @author Sánchez Sánchez Cristian Uriel
 * 
 * @version 1.0
 */
@Repository
public interface CredencialRepository extends JpaRepository<Credencial, Integer> {

    /**
     * Busca una credencial que coincida exactamente con el nombre de usuario y la contraseña dados.
     *
     * <p><b>Servicio implementado:</b> Consulta de validación de credenciales utilizada por
     * {@link com.aquitectura.spring.proyecto.proyecto_final.controllers.AutenticacionControlador#iniciarSesion}.</p>
     *
     * @param usuario nombre de usuario a consultar
     * @param contrasena contraseña asociada al usuario
     * @return un {@link Optional} que contiene la {@link Credencial} encontrada, o vacío si no hay coincidencia
     */
    Optional<Credencial> findByUsuarioAndContrasena(String usuario, String contrasena);

    /**
     * Verifica si ya existe una cuenta registrada con el nombre de usuario indicado
     *
     * <p><b>Servicio implementado:</b>  Validación del usuario no esté registrado previamente por
     * {@link com.aquitectura.spring.proyecto.proyecto_final.controllers.AutenticacionControlador#registrarCuenta}.</p>
     *
     * @param usuario nombre de usuario a verificar
     * @return {@code true} si existe un registro con ese usuario; {@code false} en caso contrario
     */
    boolean existsByUsuario(String usuario);
}
