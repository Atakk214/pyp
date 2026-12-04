package com.sistemapyp.service;

import com.sistemapyp.model.Sintoma;
import com.sistemapyp.repository.ISintomaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class SintomaService {

    private static final LocalDate FECHA_MINIMA_REGISTRO = LocalDate.of(2000, 1, 1);

    private final ISintomaRepository sintomaRepository;

    public SintomaService(ISintomaRepository sintomaRepository) {
        this.sintomaRepository = sintomaRepository;
    }

    public List<Sintoma> listarPorUsuario(String idUsuario) {
        return sintomaRepository.findByIdUsuarioOrderByFechaDescHoraDesc(idUsuario);
    }

    public List<Sintoma> listarTodos() {
        return sintomaRepository.findAllByOrderByFechaDescHoraDesc();
    }

    public Optional<Sintoma> buscarPorId(Long idSintoma) {
        return sintomaRepository.findById(idSintoma);
    }

    public long contarPorUsuario(String idUsuario) {
        return sintomaRepository.countByIdUsuario(idUsuario);
    }

    public long contarTotal() {
        return sintomaRepository.count();
    }

    public String calcularIntensidadPromedio(List<Sintoma> sintomas) {
        if (sintomas == null || sintomas.isEmpty()) {
            return "0.0";
        }
        double promedio = sintomas.stream()
                .mapToInt(Sintoma::getIntensidad)
                .average()
                .orElse(0.0);
        return String.format("%.1f", promedio);
    }

    @Transactional
    public Sintoma guardar(Sintoma sintoma) {
        if (sintoma.getFecha() != null && sintoma.getFecha().isBefore(FECHA_MINIMA_REGISTRO)) {
            throw new IllegalArgumentException("La fecha del síntoma está fuera de rango (debe ser desde el año 2000 hasta hoy).");
        }
        sintoma.setSintoma(sintoma.getSintoma().trim());
        if (sintoma.getObservaciones() != null) {
            sintoma.setObservaciones(sintoma.getObservaciones().trim());
        }
        return sintomaRepository.save(sintoma);
    }

    @Transactional
    public void eliminar(Long idSintoma) {
        if (!sintomaRepository.existsById(idSintoma)) {
            throw new IllegalArgumentException("No se encontró el registro de síntoma con ID: " + idSintoma);
        }
        sintomaRepository.deleteById(idSintoma);
    }
}
