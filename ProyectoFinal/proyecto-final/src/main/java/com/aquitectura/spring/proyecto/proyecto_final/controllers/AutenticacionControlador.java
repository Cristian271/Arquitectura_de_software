package com.aquitectura.spring.proyecto.proyecto_final.controllers;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.aquitectura.spring.proyecto.proyecto_final.models.Credencial;
import com.aquitectura.spring.proyecto.proyecto_final.repositories.CredencialRepository;

import jakarta.servlet.http.HttpSession;

/**
 * Controlador Spring MVC encargado de gestionar el flujo de autenticación de usuarios:
 * visualización del formulario de acceso y registro, inicio de sesión, creación de cuentas
 * y cierre de sesión.
 *
 * <p><b>Componente:</b> Controlador de autenticación.</p>
 * <p><b>Dependencias:</b> Consume los servicios de persistencia de
 * {@link CredencialRepository} para validar credenciales y registrar usuarios en la base de datos,
 * manipula la entidad {@link Credencial}, gestiona el estado de sesión mediante {@link HttpSession}
 * y renderiza la vista Thymeleaf {@code login.html}.</p>
 *
 * @author Reza Islas Mia Valentina
 * @author Rivera Manzanero Alessandra Anelisse
 * @author Sánchez Sánchez Cristian Uriel
 * 
 * @version 1.0
 */
@Controller
public class AutenticacionControlador {

    /**
     * Repositorio inyectado para consultar y persistir las credenciales de usuario en la base de datos.
     * <p>Visibilidad: {@code private final} | Tipo: {@link CredencialRepository} |
     * Valor por omisión: inyectado obligatoriamente por constructor (sin valor nulo por defecto).</p>
     */
    private final CredencialRepository repositorioCredencial;

    /**
     * Constructor para la inyección de dependencias del repositorio de credenciales.
     *
     * @param repositorioCredencial instancia de {@link CredencialRepository} administrada por Spring
     */
    public AutenticacionControlador(CredencialRepository repositorioCredencial) {
        this.repositorioCredencial = repositorioCredencial;
    }

    /**
     * Muestra la pantalla de inicio de sesión o redirige al menú principal si ya existe una sesión activa.
     *
     * <p><b>Servicio implementado:</b> Endpoint HTTP {@code GET /} y {@code GET /login} de la interfaz
     * de presentación de autenticación. Si el atributo de modelo {@code modoRegistro} no está presente,
     * lo inicializa en {@code false} para mostrar la pestaña de inicio de sesión.</p>
     *
     * @param sesion sesión HTTP actual donde se verifica la existencia del atributo {@code usuarioLogueado}
     * @param modelo modelo de vista utilizado para pasar el indicador {@code modoRegistro} a Thymeleaf
     * @return nombre de la vista {@code "login"} o redirección {@code "redirect:/Menu"} si ya inició sesión
     */
    @GetMapping({"/", "/login"})
    public String mostrarInicioSesion(HttpSession sesion, Model modelo) {
        if (sesion.getAttribute("usuarioLogueado") != null) {
            return "redirect:/Menu";
        }
        if (!modelo.containsAttribute("modoRegistro")) {
            modelo.addAttribute("modoRegistro", false);
        }
        return "login";
    }

    /**
     * Muestra la vista de autenticación posicionada directamente en la pestaña de registro de nueva cuenta.
     *
     * <p><b>Servicio implementado:</b> Endpoint HTTP {@code GET /registro}. Si el usuario ya tiene una
     * sesión iniciada, lo redirige a {@code /Menu}; en caso contrario activa {@code modoRegistro=true}.</p>
     *
     * @param sesion sesión HTTP actual para verificar si el usuario está autenticado
     * @param modelo modelo de vista al que se agrega {@code modoRegistro = true}
     * @return nombre de la vista {@code "login"} con el formulario de registro visible o {@code "redirect:/Menu"}
     */
    @GetMapping("/registro")
    public String mostrarRegistro(HttpSession sesion, Model modelo) {
        if (sesion.getAttribute("usuarioLogueado") != null) {
            return "redirect:/Menu";
        }
        modelo.addAttribute("modoRegistro", true);
        return "login";
    }

    /**
     * Procesa la solicitud de inicio de sesión validando el usuario y la contraseña contra la base de datos.
     *
     * <p><b>Servicio implementado:</b> Endpoint HTTP {@code POST /login}. Limpia espacios del usuario,
     * consulta {@link CredencialRepository#findByUsuarioAndContrasena(String, String)} y, si es válida,
     * guarda {@code usuarioLogueado} en {@link HttpSession}; si falla, agrega un mensaje flash de error.</p>
     *
     * @param usuario nombre de usuario enviado desde el formulario HTML
     * @param contrasena contraseña enviada desde el formulario HTML
     * @param sesion sesión HTTP en la cual se almacena el nombre del usuario autenticado
     * @param atributosRedireccion contenedor de atributos flash para notificar errores tras la redirección
     * @return {@code "redirect:/Menu"} si la autenticación es exitosa, o {@code "redirect:/login"} si falla
     */
    @PostMapping("/login")
    public String iniciarSesion(
            @RequestParam("usuario") String usuario,
            @RequestParam("contrasena") String contrasena,
            HttpSession sesion,
            RedirectAttributes atributosRedireccion) {

        String usuarioLimpio = usuario != null ? usuario.trim() : "";
        Optional<Credencial> credencialOpcional = repositorioCredencial.findByUsuarioAndContrasena(usuarioLimpio, contrasena);

        if (credencialOpcional.isPresent()) {
            sesion.setAttribute("usuarioLogueado", credencialOpcional.get().getUsuario());
            return "redirect:/Menu";
        } else {
            atributosRedireccion.addFlashAttribute("error", "Usuario o contraseña incorrectos.");
            return "redirect:/login";
        }
    }

    /**
     * Procesa el registro de una nueva cuenta de usuario validando campos no vacíos y que el usuario sea único.
     *
     * <p><b>Servicio implementado:</b> Endpoint HTTP {@code POST /registro}. Verifica que usuario y
     * contraseña contengan datos válidos y que el nombre no exista mediante
     * {@link CredencialRepository#existsByUsuario(String)}; si pasa las validaciones, persiste la nueva
     * {@link Credencial} con {@link CredencialRepository#save(Object)}.</p>
     *
     * @param usuario nombre de usuario deseado para la nueva cuenta
     * @param contrasena contraseña para la nueva cuenta
     * @param atributosRedireccion atributos flash para devolver mensajes de error ({@code errorRegistro},
     *        {@code modoRegistro}) o de confirmación ({@code exito})
     * @return redirección {@code "redirect:/login"} mostrando el resultado del registro
     */
    @PostMapping("/registro")
    public String registrarCuenta(
            @RequestParam("usuario") String usuario,
            @RequestParam("contrasena") String contrasena,
            RedirectAttributes atributosRedireccion) {

        String usuarioLimpio = usuario != null ? usuario.trim() : "";

        if (usuarioLimpio.isEmpty() || contrasena == null || contrasena.isBlank()) {
            atributosRedireccion.addFlashAttribute("errorRegistro", "Debes completar el usuario y la contraseña.");
            atributosRedireccion.addFlashAttribute("modoRegistro", true);
            return "redirect:/login";
        }

        if (repositorioCredencial.existsByUsuario(usuarioLimpio)) {
            atributosRedireccion.addFlashAttribute("errorRegistro", "El nombre de usuario '" + usuarioLimpio + "' ya está registrado.");
            atributosRedireccion.addFlashAttribute("modoRegistro", true);
            return "redirect:/login";
        }

        Credencial nuevaCredencial = new Credencial(usuarioLimpio, contrasena);
        repositorioCredencial.save(nuevaCredencial);

        atributosRedireccion.addFlashAttribute("exito", "Cuenta creada exitosamente. Ya puedes iniciar sesión con tu usuario.");
        return "redirect:/login";
    }

    /**
     * Cierra la sesión activa del usuario invalidando la sesión HTTP actual.
     *
     * <p><b>Servicio implementado:</b> Endpoint HTTP {@code GET /logout} para finalizar la sesión
     * autenticada y devolver al usuario a la pantalla de acceso.</p>
     *
     * @param sesion sesión HTTP activa que será invalidada
     * @return redirección {@code "redirect:/login"}
     */
    @GetMapping("/logout")
    public String cerrarSesion(HttpSession sesion) {
        sesion.invalidate();
        return "redirect:/login";
    }
}
