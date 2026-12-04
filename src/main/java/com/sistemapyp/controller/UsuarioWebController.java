package com.sistemapyp.controller;

import com.sistemapyp.model.Usuario;
import com.sistemapyp.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/usuarios")
public class UsuarioWebController {

    private final UsuarioService usuarioService;

    public UsuarioWebController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listarUsuarios(
            @RequestParam(name = "filtro", required = false) String filtro,
            @RequestParam(name = "q", required = false) String q,
            Model model) {

        List<Usuario> usuarios;

        if (q != null && !q.trim().isEmpty()) {
            usuarios = usuarioService.buscarPorNombre(q);
            model.addAttribute("criterioBusqueda", q.trim());
        } else if (filtro != null && !filtro.trim().isEmpty()) {
            usuarios = usuarioService.listarPorTipo(filtro.trim().toUpperCase());
            model.addAttribute("filtroActivo", filtro.trim().toUpperCase());
        } else {
            usuarios = usuarioService.listarTodos();
        }

        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalPacientes", usuarioService.contarPorTipo("PACIENTE"));
        model.addAttribute("totalSalud", usuarioService.contarPorTipo("PERSONAL_SALUD"));

        return "usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        Usuario u = new Usuario();
        u.setPais("Colombia");
        model.addAttribute("usuario", u);
        model.addAttribute("modoEdicion", false);
        model.addAttribute("titulo", "Registrar Nuevo Usuario / Paciente");
        return "usuarios/formulario";
    }

    @PostMapping("/guardar")
    public String guardarNuevoUsuario(
            @Valid @ModelAttribute("usuario") Usuario usuario,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (usuario.getPassword() == null || usuario.getPassword().trim().isEmpty()) {
            result.rejectValue("password", "error.password", "La contraseña inicial es obligatoria.");
        } else if (usuario.getPassword().length() < 4 || usuario.getPassword().length() > 50) {
            result.rejectValue("password", "error.password", "La contraseña debe tener entre 4 y 50 caracteres.");
        }

        if (result.hasErrors()) {
            model.addAttribute("modoEdicion", false);
            model.addAttribute("titulo", "Registrar Nuevo Usuario / Paciente");
            return "usuarios/formulario";
        }

        try {
            usuarioService.registrar(usuario);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Usuario con documento " + usuario.getIdUsuario() + " registrado exitosamente en MySQL.");
            return "redirect:/usuarios";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("modoEdicion", false);
            model.addAttribute("titulo", "Registrar Nuevo Usuario / Paciente");
            model.addAttribute("mensajeError", ex.getMessage());
            return "usuarios/formulario";
        }
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(
            @PathVariable("id") String id,
            Model model,
            RedirectAttributes redirectAttributes) {

        return usuarioService.buscarPorId(id)
                .map(usuario -> {
                    usuario.setPassword("");
                    model.addAttribute("usuario", usuario);
                    model.addAttribute("modoEdicion", true);
                    model.addAttribute("titulo", "Modificar Datos de Usuario PyP");
                    return "usuarios/formulario";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("mensajeError",
                            "El usuario con documento " + id + " no fue encontrado.");
                    return "redirect:/usuarios";
                });
    }

    @PostMapping("/actualizar")
    public String actualizarUsuario(
            @Valid @ModelAttribute("usuario") Usuario usuario,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (usuario.getPassword() != null && !usuario.getPassword().isEmpty()
                && (usuario.getPassword().length() < 4 || usuario.getPassword().length() > 50)) {
            result.rejectValue("password", "error.password", "La nueva contraseña debe tener entre 4 y 50 caracteres.");
        }

        if (result.hasErrors()) {
            model.addAttribute("modoEdicion", true);
            model.addAttribute("titulo", "Modificar Datos de Usuario PyP");
            return "usuarios/formulario";
        }

        try {
            usuarioService.actualizar(usuario);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Datos del usuario " + usuario.getNombre() + " actualizados con éxito en MySQL.");
            return "redirect:/usuarios";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("modoEdicion", true);
            model.addAttribute("titulo", "Modificar Datos de Usuario PyP");
            model.addAttribute("mensajeError", ex.getMessage());
            return "usuarios/formulario";
        }
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable("id") String id, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.eliminar(id);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Usuario con documento " + id + " eliminado correctamente de MySQL.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/usuarios";
    }
}
