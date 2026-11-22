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

@Controller
public class MenuControlador {

    private final EmpleadoRepository repositorioEmpleado;

    public MenuControlador(EmpleadoRepository repositorioEmpleado) {
        this.repositorioEmpleado = repositorioEmpleado;
    }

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
