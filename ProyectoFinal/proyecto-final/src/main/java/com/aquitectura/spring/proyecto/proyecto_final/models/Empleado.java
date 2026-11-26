package com.aquitectura.spring.proyecto.proyecto_final.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad JPA que representa a un empleado registrado en el sistema, mapeada a la tabla
 * {@code Empleados} de la base de datos.
 *
 * <p><b>Componente:</b> Modelo de datos / Persistencia.</p>
 * <p><b>Dependencias:</b> Utilizada por
 * {@link com.aquitectura.spring.proyecto.proyecto_final.repositories.EmpleadoRepository} para
 * ejecutar operaciones CRUD y por
 * {@link com.aquitectura.spring.proyecto.proyecto_final.controllers.MenuControlador} para mostrar,
 * crear, actualizar y eliminar registros de empleados en la vista principal.</p>
 *
 * @author Reza Islas Mia Valentina
 * @author Rivera Manzanero Alessandra Anelisse
 * @author Sánchez Sánchez Cristian Uriel
 * 
 * @version 1.0
 */
@Entity
@Table(name = "Empleados")
public class Empleado {

    /**
     * Identificador único autoincremental del empleado en la tabla {@code Empleados}.
     * <p>Visibilidad: {@code private} | Tipo: {@code Integer} | Valor por omisión: {@code null}
     * (se genera  automáticamente por la base de datos mediante {@code GenerationType.IDENTITY}).</p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /**
     * Nombre completo del empleado (columna {@code Nombre}, longitud máxima de 100 caracteres, obligatorio).
     * <p>Visibilidad: {@code private} | Tipo: {@code String} | Valor por omisión: {@code null}.</p>
     */
    @Column(name = "Nombre", nullable = false, length = 100)
    private String nombre;

    /**
     * Correo electrónico único del empleado (columna {@code Correo}, longitud máxima de 100 caracteres, obligatorio).
     * <p>Visibilidad: {@code private} | Tipo: {@code String} | Valor por omisión: {@code null}.</p>
     */
    @Column(name = "Correo", nullable = false, unique = true, length = 100)
    private String correo;

    /**
     * Dirección física del domicilio del empleado (columna {@code Direccion}, longitud máxima de 255 caracteres, obligatoria).
     * <p>Visibilidad: {@code private} | Tipo: {@code String} | Valor por omisión: {@code null}.</p>
     */
    @Column(name = "Direccion", nullable = false, length = 255)
    private String direccion;

    /**
     * Número telefónico de contacto del empleado (columna {@code Telefono}, longitud máxima de 25 caracteres, obligatorio).
     * <p>Visibilidad: {@code private} | Tipo: {@code String} | Valor por omisión: {@code null}.</p>
     */
    @Column(name = "Telefono", nullable = false, length = 25)
    private String telefono;

    /**
     * Constructor vacío requerido por el estándar JPA/Hibernate para instanciar la entidad.
     */
    public Empleado() {
    }

    /**
     * Constructor para inicializar un empleado con sus datos principales
     *
     * @param nombre nombre completo del empleado
     * @param correo correo electrónico único del empleado
     * @param direccion dirección de domicilio del empleado
     * @param telefono número telefónico de contacto del empleado
     */
    public Empleado(String nombre, String correo, String direccion, String telefono) {
        this.nombre = nombre;
        this.correo = correo;
        this.direccion = direccion;
        this.telefono = telefono;
    }

    /**
     * Obtiene el identificador único del empleado
     *
     * @return identificador numérico del empleado, o {@code null} si aún no ha sido persistido
     */
    public Integer getId() {
        return id;
    }

    /**
     * Establece el identificador único del empleado
     *
     * @param id identificador numérico a asignar al empleado
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Obtiene el nombre completo del empleado
     *
     * @return cadena con el nombre del empleado
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre completo del empleado
     *
     * @param nombre nombre completo a asignar
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene el correo electrónico del empleado
     *
     * @return cadena con el correo electrónico
     */
    public String getCorreo() {
        return correo;
    }

    /**
     * Establece el correo electrónico del empleado.
     *
     * @param correo dirección de correo electrónico única a asignar
     */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /**
     * Obtiene la dirección física del empleado.
     *
     * @return cadena con la dirección registrada
     */
    public String getDireccion() {
        return direccion;
    }

    /**
     * Establece la dirección física del empleado
     *
     * @param direccion domicilio a asignar al empleado
     */
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    /**
     * Obtiene el número telefónico del empleado
     *
     * @return cadena con el teléfono de contacto
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Establece el número telefónico del empleado
     *
     * @param telefono número de teléfono a asignar al empleado
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}
