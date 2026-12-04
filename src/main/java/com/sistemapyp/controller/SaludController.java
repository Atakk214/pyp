package com.sistemapyp.controller;

import com.sistemapyp.model.Alerta;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/salud")
public class SaludController {

    private final UsuarioService usuarioService;
    private final SintomaService sintomaService;
    private final HabitoService habitoService;
    private final AlertaService alertaService;

    public SaludController(UsuarioService usuarioService,
                           SintomaService sintomaService,
                           HabitoService habitoService,
                           AlertaService alertaService) {
        this.usuarioService = usuarioService;
        this.sintomaService = sintomaService;
        this.habitoService = habitoService;
        this.alertaService = alertaService;
    }

    @GetMapping
    public String panelSalud(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "pacienteId", required = false) String pacienteId,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Usuario> profesionalOpt = obtenerProfesionalSesion(session);
        if (profesionalOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorLogin",
                    "Inicie sesión como Personal de Salud para acceder al panel clínico.");
            return "redirect:/login";
        }

        Usuario profesional = profesionalOpt.get();
        Usuario seleccionado = cargarDatosPanel(profesional, q, pacienteId, model);

        Sintoma sintomaForm = new Sintoma();
        if (seleccionado != null) {
            sintomaForm.setIdUsuario(seleccionado.getIdUsuario());
        }
        sintomaForm.setFecha(LocalDate.now());
        sintomaForm.setHora(LocalTime.now().withSecond(0).withNano(0));
        model.addAttribute("sintomaForm", sintomaForm);
        model.addAttribute("modoEdicionSintoma", false);

        Alerta alertaForm = new Alerta();
        if (seleccionado != null) {
            alertaForm.setIdUsuario(seleccionado.getIdUsuario());
        }
        alertaForm.setNivel("MEDIA");
        model.addAttribute("alertaForm", alertaForm);

        return "salud/panel";
    }

    @PostMapping("/sintomas/guardar")
    public String guardarSintomaClinico(
            @Valid @ModelAttribute("sintomaForm") Sintoma sintomaForm,
            BindingResult result,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Usuario> profesionalOpt = obtenerProfesionalSesion(session);
        if (profesionalOpt.isEmpty()) {
            return "redirect:/login";
        }
        Usuario profesional = profesionalOpt.get();
        boolean esEdicion = sintomaForm.getIdSintoma() != null;

        if (result.hasErrors()) {
            cargarDatosPanel(profesional, null, sintomaForm.getIdUsuario(), model);
            model.addAttribute("modoEdicionSintoma", esEdicion);
            Alerta alertaForm = new Alerta();
            alertaForm.setIdUsuario(sintomaForm.getIdUsuario());
            alertaForm.setNivel("MEDIA");
            model.addAttribute("alertaForm", alertaForm);
            return "salud/panel";
        }

        try {
            sintomaService.guardar(sintomaForm);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    esEdicion
                            ? "Registro clínico actualizado en MySQL."
                            : "Nuevo registro clínico guardado en MySQL.");
            return "redirect:/salud?pacienteId=" + sintomaForm.getIdUsuario();
        } catch (IllegalArgumentException ex) {
            cargarDatosPanel(profesional, null, sintomaForm.getIdUsuario(), model);
            model.addAttribute("modoEdicionSintoma", esEdicion);
            model.addAttribute("mensajeErrorSintoma", ex.getMessage());
            Alerta alertaForm = new Alerta();
            alertaForm.setIdUsuario(sintomaForm.getIdUsuario());
            alertaForm.setNivel("MEDIA");
            model.addAttribute("alertaForm", alertaForm);
            return "salud/panel";
        }
    }

    @GetMapping("/sintomas/editar/{id}")
    public String editarSintomaClinico(@PathVariable("id") Long id,
                                       HttpSession session,
                                       Model model,
                                       RedirectAttributes redirectAttributes) {
        Optional<Usuario> profesionalOpt = obtenerProfesionalSesion(session);
        if (profesionalOpt.isEmpty()) {
            return "redirect:/login";
        }
        Usuario profesional = profesionalOpt.get();

        Optional<Sintoma> sintomaOpt = sintomaService.buscarPorId(id);
        if (sintomaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("mensajeError", "No se encontró el registro de síntoma.");
            return "redirect:/salud";
        }

        Sintoma sintoma = sintomaOpt.get();
        cargarDatosPanel(profesional, null, sintoma.getIdUsuario(), model);
        model.addAttribute("sintomaForm", sintoma);
        model.addAttribute("modoEdicionSintoma", true);

        Alerta alertaForm = new Alerta();
        alertaForm.setIdUsuario(sintoma.getIdUsuario());
        alertaForm.setNivel("MEDIA");
        model.addAttribute("alertaForm", alertaForm);

        return "salud/panel";
    }

    @GetMapping("/sintomas/eliminar/{id}")
    public String eliminarSintomaClinico(@PathVariable("id") Long id,
                                         @RequestParam(name = "pacienteId", required = false) String pacienteId,
                                         HttpSession session,
                                         RedirectAttributes redirectAttributes) {
        Optional<Usuario> profesionalOpt = obtenerProfesionalSesion(session);
        if (profesionalOpt.isEmpty()) {
            return "redirect:/login";
        }
        sintomaService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensajeExito", "Registro de síntoma eliminado correctamente de MySQL.");
        return pacienteId != null ? "redirect:/salud?pacienteId=" + pacienteId : "redirect:/salud";
    }

    @PostMapping("/alertas/guardar")
    public String emitirAlerta(
            @RequestParam("idUsuario") String idUsuario,
            @RequestParam("mensaje") String mensaje,
            @RequestParam("nivel") String nivel,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Optional<Usuario> profesionalOpt = obtenerProfesionalSesion(session);
        if (profesionalOpt.isEmpty()) {
            return "redirect:/login";
        }
        if (mensaje == null || mensaje.trim().length() < 5) {
            redirectAttributes.addFlashAttribute("mensajeError",
                    "El mensaje de la alerta preventiva debe tener al menos 5 caracteres.");
            return "redirect:/salud?pacienteId=" + idUsuario;
        }
        alertaService.crearAlerta(idUsuario, mensaje, nivel);
        redirectAttributes.addFlashAttribute("mensajeExito", "Alerta preventiva registrada en MySQL para el paciente.");
        return "redirect:/salud?pacienteId=" + idUsuario;
    }

    private Optional<Usuario> obtenerProfesionalSesion(HttpSession session) {
        Object id = session.getAttribute("usuarioId");
        if (id == null) {
            return Optional.empty();
        }
        Optional<Usuario> u = usuarioService.buscarPorId(id.toString());
        return u.filter(usr -> "PERSONAL_SALUD".equals(usr.getTipoUsuario()));
    }

    private Usuario cargarDatosPanel(Usuario profesional, String q, String pacienteId, Model model) {
        List<Usuario> pacientes = (q != null && !q.trim().isEmpty())
                ? usuarioService.buscarPorNombre(q).stream()
                        .filter(u -> "PACIENTE".equals(u.getTipoUsuario()))
                        .toList()
                : usuarioService.listarPorTipo("PACIENTE");

        Usuario seleccionado = null;
        if (pacienteId != null && !pacienteId.trim().isEmpty()) {
            seleccionado = usuarioService.buscarPorId(pacienteId.trim()).orElse(null);
        }
        if (seleccionado == null && !pacientes.isEmpty()) {
            seleccionado = pacientes.get(0);
        }

        model.addAttribute("profesional", profesional);
        model.addAttribute("criterioBusqueda", q != null ? q.trim() : "");
        model.addAttribute("pacientes", pacientes);
        model.addAttribute("pacienteSeleccionado", seleccionado);

        model.addAttribute("totalUsuarios", usuarioService.contarTotal());
        model.addAttribute("totalPacientes", usuarioService.contarPorTipo("PACIENTE"));
        model.addAttribute("totalSalud", usuarioService.contarPorTipo("PERSONAL_SALUD"));
        model.addAttribute("totalSintomas", sintomaService.contarTotal());

        if (seleccionado != null) {
            List<Sintoma> sintomasPaciente = sintomaService.listarPorUsuario(seleccionado.getIdUsuario());
            model.addAttribute("sintomasPaciente", sintomasPaciente);
            model.addAttribute("promedioIntensidad", sintomaService.calcularIntensidadPromedio(sintomasPaciente));
            model.addAttribute("habitosPaciente", habitoService.listarPorUsuario(seleccionado.getIdUsuario()));
            model.addAttribute("alertasPaciente", alertaService.listarAlertasPorUsuario(seleccionado.getIdUsuario()));
        }

        return seleccionado;
    }
}
