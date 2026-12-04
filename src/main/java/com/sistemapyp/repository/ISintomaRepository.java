package com.sistemapyp.repository;

import com.sistemapyp.model.Sintoma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ISintomaRepository extends JpaRepository<Sintoma, Long> {

    List<Sintoma> findByIdUsuarioOrderByFechaDescHoraDesc(String idUsuario);

    List<Sintoma> findAllByOrderByFechaDescHoraDesc();

    long countByIdUsuario(String idUsuario);
}
