package com.sistemapyp.repository;

import com.sistemapyp.model.Contenido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IContenidoRepository extends JpaRepository<Contenido, Long> {
}
