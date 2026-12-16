package com.sistemapyp.controller;

import com.sistemapyp.model.Usuario;
import com.sistemapyp.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/")
    public String inicio(HttpSession session) {
        Object id = session.getAttribute("usuarioId");
        if (id != null) {
            Optional<Usuario> usuarioOpt = usuarioService.buscarPorId(id.toString());
            if (usuarioOpt.isPresent()) {
                return "PACIENTE".equals(usuarioOpt.get().getTipoUsuario())
                        ? "redirect:/paciente"
                        : "redirect:/salud";
            }
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String mostrarLogin(Model model) {
        if (!model.containsAttribute("identificador")) {
            model.addAttribute("identificador", "");
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String procesarLogin(
            @RequestParam(name = "identificador", required = false) String identificador,
            @RequestParam(name = "password", required = false) String password,
            HttpSession session,
            Model model) {

        if (identificador == null || identificador.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            model.addAttribute("errorLogin", "Debe ingresar su usuario (o documento) y contraseña.");
            model.addAttribute("identificador", identificador != null ? identificador : "");
            return "auth/login";
        }

        Optional<Usuario> autenticado = usuarioService.autenticar(identificador, password);
        if (autenticado.isEmpty()) {
            model.addAttribute("errorLogin", "Usuario o contraseña incorrectos. Verifique sus credenciales.");
            model.addAttribute("identificador", identificador.trim());
            return "auth/login";
        }

        Usuario usuario = autenticado.get();
        session.setAttribute("usuarioId", usuario.getIdUsuario());
        session.setAttribute("usuarioNombre", usuario.getNombre());
        session.setAttribute("usuarioRol", usuario.getTipoUsuario());

        if ("PACIENTE".equals(usuario.getTipoUsuario())) {
            return "redirect:/paciente";
        }
        return "redirect:/salud";
    }

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        Usuario usuario = new Usuario();
        usuario.setPais("Colombia");
        usuario.setTipoUsuario("PACIENTE");
        model.addAttribute("usuario", usuario);
        return "auth/registro";
    }

    @PostMapping("/registro")
    public String procesarRegistro(
            @Valid @ModelAttribute("usuario") Usuario usuario,
            BindingResult result,
            @RequestParam(name = "confirmarPassword", required = false) String confirmarPassword,
            RedirectAttributes redirectAttributes,
            Model model) {

        // Todo registro público en la plataforma crea únicamente cuentas con rol PACIENTE.
        usuario.setTipoUsuario("PACIENTE");

        String password = usuario.getPassword();
        if (password == null || password.trim().isEmpty()) {
            result.rejectValue("password", "error.password", "La contraseña es obligatoria.");
        } else if (password.length() < 4 || password.length() > 50) {
            result.rejectValue("password", "error.password", "La contraseña debe tener entre 4 y 50 caracteres.");
        }

        if (confirmarPassword == null || confirmarPassword.isEmpty() || !confirmarPassword.equals(password)) {
            model.addAttribute("errorConfirmarPassword", "La confirmación de contraseña no coincide.");
        }

        if (result.hasErrors() || model.containsAttribute("errorConfirmarPassword")) {
            return "auth/registro";
        }

        try {
            usuarioService.registrar(usuario);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Cuenta registrada exitosamente en MySQL para " + usuario.getNombre()
                            + " (Usuario: " + usuario.getUsername() + "). Ya puede iniciar sesión.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("mensajeError", ex.getMessage());
            return "auth/registro";
        }
    }

    @GetMapping("/logout")
    public String cerrarSesion(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("mensajeExito", "Sesión cerrada correctamente.");
        return "redirect:/login";
    }
}
