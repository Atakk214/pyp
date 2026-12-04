package com.sistemapyp.service;

import com.sistemapyp.model.Usuario;
import com.sistemapyp.repository.IUsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private static final LocalDate FECHA_MINIMA_NACIMIENTO = LocalDate.of(1900, 1, 1);

    private final IUsuarioRepository usuarioRepository;

    public UsuarioService(IUsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public List<Usuario> listarPorTipo(String tipoUsuario) {
        return usuarioRepository.findByTipoUsuarioOrderByNombreAsc(tipoUsuario);
    }

    public List<Usuario> buscarPorNombre(String criterio) {
        if (criterio == null || criterio.trim().isEmpty()) {
            return usuarioRepository.findAll();
        }
        return usuarioRepository.findByNombreContainingIgnoreCase(criterio.trim());
    }

    public Optional<Usuario> buscarPorId(String idUsuario) {
        if (idUsuario == null || idUsuario.trim().isEmpty()) {
            return Optional.empty();
        }
        return usuarioRepository.findById(idUsuario.trim());
    }

    public long contarPorTipo(String tipoUsuario) {
        return usuarioRepository.countByTipoUsuario(tipoUsuario);
    }

    public long contarTotal() {
        return usuarioRepository.count();
    }

    /**
     * Autentica un usuario por nombre de usuario (username) o documento (idUsuario)
     * validando contra la base de datos MySQL.
     */
    public Optional<Usuario> autenticar(String identificador, String password) {
        if (identificador == null || identificador.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return Optional.empty();
        }

        String clave = identificador.trim();
        Optional<Usuario> encontrado = usuarioRepository.findByUsernameIgnoreCase(clave);
        if (encontrado.isEmpty()) {
            encontrado = usuarioRepository.findById(clave);
        }

        return encontrado.filter(u -> u.getPassword() != null && u.getPassword().equals(password));
    }

    @Transactional
    public Usuario registrar(Usuario usuario) {
        String idLimpio = usuario.getIdUsuario().trim();
        if (usuarioRepository.existsById(idLimpio)) {
            throw new IllegalArgumentException("Ya existe un usuario registrado con el documento: " + idLimpio);
        }

        if (usuario.getUsername() != null && !usuario.getUsername().trim().isEmpty()) {
            String userLimpio = usuario.getUsername().trim();
            if (usuarioRepository.existsByUsernameIgnoreCase(userLimpio)) {
                throw new IllegalArgumentException("El nombre de usuario '" + userLimpio + "' ya está en uso.");
            }
            usuario.setUsername(userLimpio);
        }

        validarRangoFechaNacimiento(usuario.getFechaNacimiento());

        usuario.setIdUsuario(idLimpio);
        usuario.setNombre(usuario.getNombre().trim());
        if (usuario.getCorreo() != null) {
            usuario.setCorreo(usuario.getCorreo().trim().toLowerCase());
        }
        if (usuario.getPais() != null) {
            usuario.setPais(usuario.getPais().trim());
        }
        if (usuario.getTelefono() != null) {
            usuario.setTelefono(usuario.getTelefono().trim());
        }
        if (usuario.getTipoUsuario() != null) {
            usuario.setTipoUsuario(usuario.getTipoUsuario().trim().toUpperCase());
        }
        if (usuario.getPassword() == null || usuario.getPassword().trim().isEmpty()) {
            usuario.setPassword("1234");
        }

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario actualizar(Usuario usuario) {
        String idLimpio = usuario.getIdUsuario().trim();
        Usuario existente = usuarioRepository.findById(idLimpio)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró ningún usuario con el documento: " + idLimpio + " para actualizar."));

        if (usuario.getUsername() != null && !usuario.getUsername().trim().isEmpty()) {
            String userLimpio = usuario.getUsername().trim();
            Optional<Usuario> porUsername = usuarioRepository.findByUsernameIgnoreCase(userLimpio);
            if (porUsername.isPresent() && !porUsername.get().getIdUsuario().equals(idLimpio)) {
                throw new IllegalArgumentException("El nombre de usuario '" + userLimpio + "' ya pertenece a otro usuario.");
            }
            usuario.setUsername(userLimpio);
        }

        validarRangoFechaNacimiento(usuario.getFechaNacimiento());

        usuario.setIdUsuario(idLimpio);
        usuario.setNombre(usuario.getNombre().trim());
        if (usuario.getCorreo() != null) {
            usuario.setCorreo(usuario.getCorreo().trim().toLowerCase());
        }
        if (usuario.getPais() != null) {
            usuario.setPais(usuario.getPais().trim());
        }
        if (usuario.getTelefono() != null) {
            usuario.setTelefono(usuario.getTelefono().trim());
        }
        if (usuario.getTipoUsuario() != null) {
            usuario.setTipoUsuario(usuario.getTipoUsuario().trim().toUpperCase());
        }
        if (usuario.getPassword() == null || usuario.getPassword().trim().isEmpty()) {
            usuario.setPassword(existente.getPassword());
        }

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void eliminar(String idUsuario) {
        if (!usuarioRepository.existsById(idUsuario.trim())) {
            throw new IllegalArgumentException("No es posible eliminar: el documento " + idUsuario + " no existe en el sistema.");
        }
        usuarioRepository.deleteById(idUsuario.trim());
    }

    private void validarRangoFechaNacimiento(LocalDate fechaNacimiento) {
        if (fechaNacimiento != null && fechaNacimiento.isBefore(FECHA_MINIMA_NACIMIENTO)) {
            throw new IllegalArgumentException("La fecha de nacimiento está fuera del rango lógico permitido (debe ser posterior a 1900-01-01).");
        }
    }
}
