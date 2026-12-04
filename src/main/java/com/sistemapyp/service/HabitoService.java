package com.sistemapyp.service;

import com.sistemapyp.model.Habito;
import com.sistemapyp.repository.IHabitoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class HabitoService {

    private final IHabitoRepository habitoRepository;

    public HabitoService(IHabitoRepository habitoRepository) {
        this.habitoRepository = habitoRepository;
    }

    public List<Habito> listarPorUsuario(String idUsuario) {
        return habitoRepository.findByIdUsuarioOrderByIdHabitoDesc(idUsuario);
    }

    public long contarPorUsuario(String idUsuario) {
        return habitoRepository.countByIdUsuario(idUsuario);
    }

    @Transactional
    public Habito guardar(Habito habito) {
        habito.setHabito(habito.getHabito().trim());
        habito.setFrecuencia(habito.getFrecuencia().trim());
        return habitoRepository.save(habito);
    }

    @Transactional
    public void eliminar(Long idHabito) {
        habitoRepository.deleteById(idHabito);
    }
}
