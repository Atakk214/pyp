package com.sistemapyp.repository;

import com.sistemapyp.model.Habito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IHabitoRepository extends JpaRepository<Habito, Long> {

    List<Habito> findByIdUsuarioOrderByIdHabitoDesc(String idUsuario);

    long countByIdUsuario(String idUsuario);
}
