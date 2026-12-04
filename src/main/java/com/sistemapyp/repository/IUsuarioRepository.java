package com.sistemapyp.repository;

import com.sistemapyp.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IUsuarioRepository extends JpaRepository<Usuario, String> {

    List<Usuario> findByTipoUsuarioOrderByNombreAsc(String tipoUsuario);

    List<Usuario> findByNombreContainingIgnoreCase(String criterio);

    long countByTipoUsuario(String tipoUsuario);

    Optional<Usuario> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);
}
