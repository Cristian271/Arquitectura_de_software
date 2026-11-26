package com.aquitectura.spring.proyecto.proyecto_final.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.aquitectura.spring.proyecto.proyecto_final.models.Empleado;
import com.aquitectura.spring.proyecto.proyecto_final.repositories.EmpleadoRepository;

import jakarta.servlet.http.HttpSession;

/**
 * Controlador Spring MVC encargado de la gestión integral (operaciones CRUD) de los empleados
 * en el panel principal del sistema.
 *
 * <p><b>Componente:</b> Controlador de gestión de wmpleados (Menú principal).</p>
 * <p><b>Dependencias:</b> Utiliza los servicios de acceso a datos de {@link EmpleadoRepository}
 * para consultar, insertar, actualizar y eliminar registros de {@link Empleado}; verifica la sesión
 * activa mediante {@link HttpSession} (atributo {@code usuarioLogueado}) y envía datos hacia la
 * plantilla Thymeleaf {@code Menu.html}.</p>
 *
 * @author Reza Islas Mia Valentina
 * @author Rivera Manzanero Alessandra Anelisse
 * @author Sánchez Sánchez Cristian Uriel
 * 
 * @version 1.0
 */
@Controller
public class MenuControlador {

    /**
     * Repositorio inyectado para realizar las operaciones de persistencia sobre la tabla {@code Empleados}.
     * <p>Visibilidad: {@code private final} | Tipo: {@link EmpleadoRepository} |
     * Valor por omisión: inyectado obligatoriamente por constructor (sin valor nulo por defecto).</p>
     */
    private final EmpleadoRepository repositorioEmpleado;

    /**
     * Constructor para la inyección de dependencias del repositorio de empleados.
     *
     * @param repositorioEmpleado instancia de {@link EmpleadoRepository} proporcionada por el contenedor Spring
     */
    public MenuControlador(EmpleadoRepository repositorioEmpleado) {
        this.repositorioEmpleado = repositorioEmpleado;
    }

    /**
     * Despliega el menú principal con el listado completo de empleados registrados.
     *
     * <p><b>Servicio implementado:</b> Endpoints HTTP {@code GET /Menu} y {@code GET /menu}. Valida
     * que exista una sesión iniciada; de lo contrario redirige al inicio de sesión. Recupera todos
     * los empleados mediante {@link EmpleadoRepository#findAll()} y los coloca en el modelo junto con
     * el nombre del usuario actual.</p>
     *
     * @param sesion sesión HTTP actual donde se comprueba el atributo {@code usuarioLogueado}
     * @param modelo modelo de vista donde se cargan {@code usuarioActual} y {@code empleados}
     * @return nombre de la vista {@code "Menu"} si hay sesión activa, o {@code "redirect:/login"}
     */
    @GetMapping({"/Menu", "/menu"})
    public String mostrarMenu(HttpSession sesion, Model modelo) {
        Object usuarioLogueado = sesion.getAttribute("usuarioLogueado");
        if (usuarioLogueado == null) {
            return "redirect:/login";
        }

        List<Empleado> listaEmpleados = repositorioEmpleado.findAll();
        modelo.addAttribute("usuarioActual", usuarioLogueado.toString());
        modelo.addAttribute("empleados", listaEmpleados);
        return "Menu";
    }

    /**
     * Registra un nuevo empleado en la base de datos previa validación de sesión y correo único.
     *
     * <p><b>Servicio implementado:</b> Endpoint HTTP {@code POST /Menu/guardar} (Operación alta / Create).
     * Verifica la existencia del correo con {@link EmpleadoRepository#existsByCorreo(String)} antes de
     * guardar una nueva instancia de {@link Empleado} mediante {@link EmpleadoRepository#save(Object)}.</p>
     *
     * @param nombre nombre completo del nuevo empleado
     * @param correo correo electrónico único del empleado
     * @param direccion domicilio del empleado
     * @param telefono número telefónico de contacto
     * @param sesion sesión HTTP actual para validar autenticación
     * @param atributosRedireccion atributospara reportar {@code exito} o {@code error} al menú
     * @return {@code "redirect:/Menu"} tras procesar la solicitud, o {@code "redirect:/login"} sin sesión
     */
    @PostMapping("/Menu/guardar")
    public String guardarEmpleado(
            @RequestParam("nombre") String nombre,
            @RequestParam("correo") String correo,
            @RequestParam("direccion") String direccion,
            @RequestParam("telefono") String telefono,
            HttpSession sesion,
            RedirectAttributes atributosRedireccion) {

        if (sesion.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }

        String correoLimpio = correo.trim();
        if (repositorioEmpleado.existsByCorreo(correoLimpio)) {
            atributosRedireccion.addFlashAttribute("error", "Ya existe un empleado con el correo '" + correoLimpio + "'.");
            return "redirect:/Menu";
        }

        Empleado nuevoEmpleado = new Empleado(nombre.trim(), correoLimpio, direccion.trim(), telefono.trim());
        repositorioEmpleado.save(nuevoEmpleado);
        atributosRedireccion.addFlashAttribute("exito", "Empleado añadido correctamente.");
        return "redirect:/Menu";
    }

    /**
     * Actualiza los datos de un empleado existente identificado por su ID.
     *
     * <p><b>Servicio implementado:</b> Endpoint HTTP {@code POST /Menu/actualizar} (Operación modificación / Update).
     * Comprueba que el registro exista mediante {@link EmpleadoRepository#findById(Object)} y valida
     * con {@link EmpleadoRepository#findByCorreo(String)} que el nuevo correo no pertenezca a otro
     * empleado distinto antes de persistir los cambios.</p>
     *
     * @param id identificador único del empleado a modificar
     * @param nombre nuevo nombre completo del empleado
     * @param correo nuevo correo electrónico del empleado
     * @param direccion nueva dirección física del empleado
     * @param telefono nuevo número telefónico del empleado
     * @param sesion sesión HTTP actual para validar autenticación
     * @param atributosRedireccion atributos para informar el resultado ({@code exito} o {@code error})
     * @return {@code "redirect:/Menu"} tras intentar la actualización, o {@code "redirect:/login"} sin sesión
     */
    @PostMapping("/Menu/actualizar")
    public String actualizarEmpleado(
            @RequestParam("id") Integer id,
            @RequestParam("nombre") String nombre,
            @RequestParam("correo") String correo,
            @RequestParam("direccion") String direccion,
            @RequestParam("telefono") String telefono,
            HttpSession sesion,
            RedirectAttributes atributosRedireccion) {

        if (sesion.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }

        Optional<Empleado> empleadoOpcional = repositorioEmpleado.findById(id);
        if (empleadoOpcional.isEmpty()) {
            atributosRedireccion.addFlashAttribute("error", "No se encontró el empleado a modificar.");
            return "redirect:/Menu";
        }

        String correoLimpio = correo.trim();
        Optional<Empleado> existenteConCorreo = repositorioEmpleado.findByCorreo(correoLimpio);
        if (existenteConCorreo.isPresent() && !existenteConCorreo.get().getId().equals(id)) {
            atributosRedireccion.addFlashAttribute("error", "El correo '" + correoLimpio + "' ya pertenece a otro empleado.");
            return "redirect:/Menu";
        }

        Empleado empleado = empleadoOpcional.get();
        empleado.setNombre(nombre.trim());
        empleado.setCorreo(correoLimpio);
        empleado.setDireccion(direccion.trim());
        empleado.setTelefono(telefono.trim());
        repositorioEmpleado.save(empleado);

        atributosRedireccion.addFlashAttribute("exito", "Empleado modificado correctamente.");
        return "redirect:/Menu";
    }

    /**
     * Elimina de forma individual un empleado según su identificador en la ruta.
     *
     * <p><b>Servicio implementado:</b> Endpoint HTTP {@code POST /Menu/eliminar/{id}} (Operación baja individual / Delete).
     * Verifica su existencia mediante {@link EmpleadoRepository#existsById(Object)} y lo elimina con
     * {@link EmpleadoRepository#deleteById(Object)}.</p>
     *
     * @param id identificador único del empleado recibido como variable de ruta
     * @param sesion sesión HTTP actual para validar autenticación
     * @param atributosRedireccion atributos para comunicar confirmación o error
     * @return {@code "redirect:/Menu"} tras procesar la eliminación, o {@code "redirect:/login"} sin sesión
     */
    @PostMapping("/Menu/eliminar/{id}")
    public String eliminarEmpleado(
            @PathVariable("id") Integer id,
            HttpSession sesion,
            RedirectAttributes atributosRedireccion) {

        if (sesion.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }

        if (repositorioEmpleado.existsById(id)) {
            repositorioEmpleado.deleteById(id);
            atributosRedireccion.addFlashAttribute("exito", "Empleado eliminado correctamente.");
        } else {
            atributosRedireccion.addFlashAttribute("error", "El empleado ya no existe.");
        }
        return "redirect:/Menu";
    }

    /**
     * Elimina múltiples empleados seleccionados mediante sus casillas de verificación.
     *
     * <p><b>Servicio implementado:</b> Endpoint HTTP {@code POST /Menu/eliminar-seleccionados}
     * (Operación baja múltiple / Batch Delete). Valida que la lista de IDs no sea nula ni vacía y
     * ejecuta {@link EmpleadoRepository#deleteAllById(Iterable)}.</p>
     *
     * @param listaIds lista opcional de identificadores de los empleados seleccionados a eliminar
     * @param sesion sesión HTTP actual para validar autenticación
     * @param atributosRedireccion atributos flash con el conteo de registros eliminados o mensaje de error
     * @return {@code "redirect:/Menu"} tras completar la acción, o {@code "redirect:/login"} sin sesión
     */
    @PostMapping("/Menu/eliminar-seleccionados")
    public String eliminarSeleccionados(
            @RequestParam(value = "ids", required = false) List<Integer> listaIds,
            HttpSession sesion,
            RedirectAttributes atributosRedireccion) {

        if (sesion.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }

        if (listaIds == null || listaIds.isEmpty()) {
            atributosRedireccion.addFlashAttribute("error", "Selecciona al menos un empleado en la casilla para eliminar.");
            return "redirect:/Menu";
        }

        repositorioEmpleado.deleteAllById(listaIds);
        atributosRedireccion.addFlashAttribute("exito", "Se eliminaron " + listaIds.size() + " registro(s) correctamente.");
        return "redirect:/Menu";
    }
}
