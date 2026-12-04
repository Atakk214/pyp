package com.sistemapyp.service;

import com.sistemapyp.model.Alerta;
import com.sistemapyp.model.Contenido;
import com.sistemapyp.repository.IAlertaRepository;
import com.sistemapyp.repository.IContenidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AlertaService {

    private final IAlertaRepository alertaRepository;
    private final IContenidoRepository contenidoRepository;

    public AlertaService(IAlertaRepository alertaRepository, IContenidoRepository contenidoRepository) {
        this.alertaRepository = alertaRepository;
        this.contenidoRepository = contenidoRepository;
    }

    public List<Alerta> listarAlertasPorUsuario(String idUsuario) {
        return alertaRepository.findByIdUsuarioOrderByFechaDescHoraDesc(idUsuario);
    }

    public long contarAlertasPorUsuario(String idUsuario) {
        return alertaRepository.countByIdUsuario(idUsuario);
    }

    public List<Contenido> listarContenidosEducativos() {
        return contenidoRepository.findAll();
    }

    @Transactional
    public Alerta crearAlerta(String idUsuario, String mensaje, String nivel) {
        Alerta alerta = new Alerta(
                idUsuario,
                mensaje.trim(),
                LocalDate.now(),
                LocalTime.now().withSecond(0).withNano(0),
                nivel
        );
        return alertaRepository.save(alerta);
    }

    @Transactional
    public void eliminarAlerta(Long idAlerta) {
        alertaRepository.deleteById(idAlerta);
    }
}
