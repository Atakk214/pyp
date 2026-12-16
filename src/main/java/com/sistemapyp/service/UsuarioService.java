package com.sistemapyp.service;

import com.sistemapyp.model.Usuario;
import com.sistemapyp.repository.IUsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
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
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(IUsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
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
     * validando su contraseña contra la base de datos.
     * Soporta contraseñas almacenadas con hash BCrypt y mantiene compatibilidad
     * temporal con cuentas ficticias anteriores en texto plano.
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

        return encontrado.filter(u -> coincidePassword(password, u.getPassword()));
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

        // Se exige una contraseña explícita; no se asignan contraseñas fijas predeterminadas.
        if (usuario.getPassword() == null || usuario.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña es obligatoria para registrar un usuario.");
        }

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

        // Genera el hash de contraseñas con BCrypt solo si aún no está almacenada como hash.
        if (!esHashBcrypt(usuario.getPassword())) {
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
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

        // Si no se envía nueva contraseña, se conserva la existente sin volver a generar hash.
        if (usuario.getPassword() == null || usuario.getPassword().trim().isEmpty()) {
            usuario.setPassword(existente.getPassword());
        } else if (!usuario.getPassword().equals(existente.getPassword()) && !esHashBcrypt(usuario.getPassword())) {
            // Solo se aplica hash BCrypt cuando se ingresa una contraseña nueva en texto plano.
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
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

    /**
     * Verifica si una cadena ya corresponde a un hash BCrypt estándar
     * (prefijo $2a$, $2b$ o $2y$ y longitud exacta de 60 caracteres).
     */
    private boolean esHashBcrypt(String valor) {
        if (valor == null || valor.length() != 60) {
            return false;
        }
        return valor.startsWith("$2a$") || valor.startsWith("$2b$") || valor.startsWith("$2y$");
    }

    /**
     * Compara la contraseña ingresada por el usuario con la almacenada en base de datos.
     * - Si está en formato BCrypt, usa passwordEncoder.matches().
     * - Si es un registro ficticio anterior sin hash, aplica comparación temporal.
     */
    private boolean coincidePassword(String passwordIngresada, String passwordAlmacenada) {
        if (passwordAlmacenada == null || passwordAlmacenada.isEmpty()) {
            return false;
        }
        if (esHashBcrypt(passwordAlmacenada)) {
            return passwordEncoder.matches(passwordIngresada, passwordAlmacenada);
        }
        return passwordAlmacenada.equals(passwordIngresada);
    }
}
