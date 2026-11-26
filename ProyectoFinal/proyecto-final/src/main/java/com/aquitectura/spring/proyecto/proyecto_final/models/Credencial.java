package com.aquitectura.spring.proyecto.proyecto_final.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad JPA que representa una cuenta de acceso en el sistema, mapeada a la tabla
 * {@code credenciales} de la base de datos.
 *
 * <p><b>Componente:</b> Modelo de datos / Persistencia.</p>
 * <p><b>Dependencias:</b> Utilizada por
 * {@link com.aquitectura.spring.proyecto.proyecto_final.repositories.CredencialRepository} para
 * operaciones de persistencia y por
 * {@link com.aquitectura.spring.proyecto.proyecto_final.controllers.AutenticacionControlador} para
 * validar inicios de sesión y registrar nuevas cuentas.</p>
 *
 * @author Reza Islas Mia Valentina
 * @author Rivera Manzanero Alessandra Anelisse
 * @author Sánchez Sánchez Cristian Uriel
 * 
 * @version 1.0
 */
@Entity
@Table(name = "credenciales")
public class Credencial {

    /**
     * Identificador único autoincremental de la credencial en la tabla {@code credenciales}.
     * <p>Visibilidad: {@code private} | Tipo: {@code Integer} | Valor por omisión: {@code null}
     * (se asigna automáticamente por la base de datos mediante {@code GenerationType.IDENTITY}).</p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /**
     * Nombre de usuario único para iniciar sesión (longitud máxima de 50 caracteres, obligatorio).
     * <p>Visibilidad: {@code private} | Tipo: {@code String} | Valor por omisión: {@code null}.</p>
     */
    @Column(name = "usuario", nullable = false, unique = true, length = 50)
    private String usuario;

    /**
     * Contraseña asociada al usuario (longitud máxima de 255 caracteres, obligatoria).
     * <p>Visibilidad: {@code private} | Tipo: {@code String} | Valor por omisión: {@code null}.</p>
     */
    @Column(name = "contrasena", nullable = false, length = 255)
    private String contrasena;

    /**
     * Constructor vacío requerido por el estándar JPA/Hibernate para instanciar la entidad
     */
    public Credencial() {
    }

    /**
     * Constructor para crear una nueva credencial con usuario y contraseña
     *
     * @param usuario nombre de usuario único de la cuenta
     * @param contrasena contraseña de acceso asociada al usuario
     */
    public Credencial(String usuario, String contrasena) {
        this.usuario = usuario;
        this.contrasena = contrasena;
    }

    /**
     * Obtiene el identificador único de la credencial
     *
     * @return identificador numérico de la credencial, o {@code null} si aún no ha sido almacenada
     */
    public Integer getId() {
        return id;
    }

    /**
     * Establece el identificador único de la credencial
     *
     * @param id identificador numérico a asignar a la credencial
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Obtiene el nombre de usuario de la credencial
     *
     * @return cadena con el nombre de usuario
     */
    public String getUsuario() {
        return usuario;
    }

    /**
     * Establece el nombre de usuario de la credencial.
     *
     * @param usuario nombre de usuario único a asignar
     */
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    /**
     * Obtiene la contraseña de la credencial
     *
     * @return cadena con la contraseña almacenada
     */
    public String getContrasena() {
        return contrasena;
    }

    /**
     * Establece la contraseña de la credencial
     *
     * @param contrasena contraseña a asignar a la cuenta
     */
    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
}
