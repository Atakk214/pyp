package com.sistemapyp.controller;

import com.sistemapyp.model.Habito;
import com.sistemapyp.model.Sintoma;
import com.sistemapyp.model.Usuario;
import com.sistemapyp.service.AlertaService;
import com.sistemapyp.service.HabitoService;
import com.sistemapyp.service.SintomaService;
import com.sistemapyp.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/paciente")
public class PacienteController {

    private final UsuarioService usuarioService;
    private final SintomaService sintomaService;
    private final HabitoService habitoService;
    private final AlertaService alertaService;

    public PacienteController(UsuarioService usuarioService,
                              SintomaService sintomaService,
                              HabitoService habitoService,
                              AlertaService alertaService) {
        this.usuarioService = usuarioService;
        this.sintomaService = sintomaService;
        this.habitoService = habitoService;
        this.alertaService = alertaService;
    }

    @GetMapping
    public String panelPaciente(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = obtenerPacienteSesion(session);
        if (usuarioOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorLogin", "Inicie sesión como paciente para acceder a su panel.");
            return "redirect:/login";
        }

        Usuario paciente = usuarioOpt.get();
        cargarDatosPanel(paciente, model);

        Sintoma nuevoSintoma = new Sintoma();
        nuevoSintoma.setIdUsuario(paciente.getIdUsuario());
        nuevoSintoma.setFecha(LocalDate.now());
        nuevoSintoma.setHora(LocalTime.now().withSecond(0).withNano(0));
        model.addAttribute("sintomaForm", nuevoSintoma);
        model.addAttribute("modoEdicionSintoma", false);

        Habito nuevoHabito = new Habito();
        nuevoHabito.setIdUsuario(paciente.getIdUsuario());
        model.addAttribute("habitoForm", nuevoHabito);

        return "paciente/panel";
    }

    @PostMapping("/sintomas/guardar")
    public String guardarSintoma(
            @Valid @ModelAttribute("sintomaForm") Sintoma sintomaForm,
            BindingResult result,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Usuario> usuarioOpt = obtenerPacienteSesion(session);
        if (usuarioOpt.isEmpty()) {
            return "redirect:/login";
        }
        Usuario paciente = usuarioOpt.get();
        sintomaForm.setIdUsuario(paciente.getIdUsuario());
        boolean esEdicion = sintomaForm.getIdSintoma() != null;

        if (result.hasErrors()) {
            cargarDatosPanel(paciente, model);
            model.addAttribute("modoEdicionSintoma", esEdicion);
            Habito nuevoHabito = new Habito();
            nuevoHabito.setIdUsuario(paciente.getIdUsuario());
            model.addAttribute("habitoForm", nuevoHabito);
            return "paciente/panel";
        }

        try {
            sintomaService.guardar(sintomaForm);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    esEdicion
                            ? "Registro de síntoma actualizado correctamente en MySQL."
                            : "Síntoma registrado y guardado en MySQL correctamente.");
            return "redirect:/paciente";
        } catch (IllegalArgumentException ex) {
            cargarDatosPanel(paciente, model);
            model.addAttribute("modoEdicionSintoma", esEdicion);
            model.addAttribute("mensajeErrorSintoma", ex.getMessage());
            Habito nuevoHabito = new Habito();
            nuevoHabito.setIdUsuario(paciente.getIdUsuario());
            model.addAttribute("habitoForm", nuevoHabito);
            return "paciente/panel";
        }
    }

    @GetMapping("/sintomas/editar/{id}")
    public String editarSintoma(@PathVariable("id") Long id,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = obtenerPacienteSesion(session);
        if (usuarioOpt.isEmpty()) {
            return "redirect:/login";
        }
        Usuario paciente = usuarioOpt.get();

        Optional<Sintoma> sintomaOpt = sintomaService.buscarPorId(id);
        if (sintomaOpt.isEmpty() || !sintomaOpt.get().getIdUsuario().equals(paciente.getIdUsuario())) {
            redirectAttributes.addFlashAttribute("mensajeError", "No se encontró el síntoma solicitado.");
            return "redirect:/paciente";
        }

        cargarDatosPanel(paciente, model);
        model.addAttribute("sintomaForm", sintomaOpt.get());
        model.addAttribute("modoEdicionSintoma", true);

        Habito nuevoHabito = new Habito();
        nuevoHabito.setIdUsuario(paciente.getIdUsuario());
        model.addAttribute("habitoForm", nuevoHabito);

        return "paciente/panel";
    }

    @GetMapping("/sintomas/eliminar/{id}")
    public String eliminarSintoma(@PathVariable("id") Long id,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = obtenerPacienteSesion(session);
        if (usuarioOpt.isEmpty()) {
            return "redirect:/login";
        }
        Usuario paciente = usuarioOpt.get();

        Optional<Sintoma> sintomaOpt = sintomaService.buscarPorId(id);
        if (sintomaOpt.isPresent() && sintomaOpt.get().getIdUsuario().equals(paciente.getIdUsuario())) {
            sintomaService.eliminar(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Síntoma eliminado correctamente de MySQL.");
        } else {
            redirectAttributes.addFlashAttribute("mensajeError", "No fue posible eliminar el registro solicitado.");
        }
        return "redirect:/paciente";
    }

    @PostMapping("/habitos/guardar")
    public String guardarHabito(
            @Valid @ModelAttribute("habitoForm") Habito habitoForm,
            BindingResult result,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Usuario> usuarioOpt = obtenerPacienteSesion(session);
        if (usuarioOpt.isEmpty()) {
            return "redirect:/login";
        }
        Usuario paciente = usuarioOpt.get();
        habitoForm.setIdUsuario(paciente.getIdUsuario());

        if (result.hasErrors()) {
            cargarDatosPanel(paciente, model);
            Sintoma nuevoSintoma = new Sintoma();
            nuevoSintoma.setIdUsuario(paciente.getIdUsuario());
            nuevoSintoma.setFecha(LocalDate.now());
            nuevoSintoma.setHora(LocalTime.now().withSecond(0).withNano(0));
            model.addAttribute("sintomaForm", nuevoSintoma);
            model.addAttribute("modoEdicionSintoma", false);
            return "paciente/panel";
        }

        habitoService.guardar(habitoForm);
        redirectAttributes.addFlashAttribute("mensajeExito", "Hábito saludable guardado en MySQL.");
        return "redirect:/paciente";
    }

    @GetMapping("/habitos/eliminar/{id}")
    public String eliminarHabito(@PathVariable("id") Long id,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = obtenerPacienteSesion(session);
        if (usuarioOpt.isEmpty()) {
            return "redirect:/login";
        }
        habitoService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensajeExito", "Hábito eliminado correctamente.");
        return "redirect:/paciente";
    }

    private Optional<Usuario> obtenerPacienteSesion(HttpSession session) {
        Object id = session.getAttribute("usuarioId");
        if (id == null) {
            return Optional.empty();
        }
        return usuarioService.buscarPorId(id.toString());
    }

    private void cargarDatosPanel(Usuario paciente, Model model) {
        List<Sintoma> sintomas = sintomaService.listarPorUsuario(paciente.getIdUsuario());
        model.addAttribute("paciente", paciente);
        model.addAttribute("sintomas", sintomas);
        model.addAttribute("promedioIntensidad", sintomaService.calcularIntensidadPromedio(sintomas));
        model.addAttribute("habitos", habitoService.listarPorUsuario(paciente.getIdUsuario()));
        model.addAttribute("alertas", alertaService.listarAlertasPorUsuario(paciente.getIdUsuario()));
        model.addAttribute("contenidos", alertaService.listarContenidosEducativos());
    }
}
