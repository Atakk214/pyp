package com.sistemapyp.repository;

import com.sistemapyp.model.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IAlertaRepository extends JpaRepository<Alerta, Long> {

    List<Alerta> findByIdUsuarioOrderByFechaDescHoraDesc(String idUsuario);

    long countByIdUsuario(String idUsuario);
}
