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

@Controller
public class AutenticacionControlador {

    private final CredencialRepository repositorioCredencial;

    public AutenticacionControlador(CredencialRepository repositorioCredencial) {
        this.repositorioCredencial = repositorioCredencial;
    }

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

    @GetMapping("/registro")
    public String mostrarRegistro(HttpSession sesion, Model modelo) {
        if (sesion.getAttribute("usuarioLogueado") != null) {
            return "redirect:/Menu";
        }
        modelo.addAttribute("modoRegistro", true);
        return "login";
    }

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

    @GetMapping("/logout")
    public String cerrarSesion(HttpSession sesion) {
        sesion.invalidate();
        return "redirect:/login";
    }
}
