package com.de.escritorio.escritorio.service;

import com.de.escritorio.escritorio.exception.ResourceNotFoundException;
import com.de.escritorio.escritorio.exception.ValidationException;
import com.de.escritorio.escritorio.model.Usuario;
import com.de.escritorio.escritorio.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Servicio profesional para la gestión de usuarios
 * Incluye validaciones, encriptación de contraseñas y lógica de negocio
 */
@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    
    // Patrones de validación
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{3,20}$");
    private static final int MIN_PASSWORD_LENGTH = 8;

    @Autowired
    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Obtiene todos los usuarios activos
     * @return lista de usuarios activos
     */
    @Transactional(readOnly = true)
    public List<Usuario> findAll() {
        return usuarioRepository.findAll().stream()
                .filter(Usuario::isActivo)
                .toList();
    }

    /**
     * Obtiene todos los usuarios (incluyendo inactivos) - Solo para administradores
     * @return lista completa de usuarios
     */
    @Transactional(readOnly = true)
    public List<Usuario> findAllIncludingInactive() {
        return usuarioRepository.findAll();
    }

    /**
     * Busca un usuario por ID
     * @param id ID del usuario
     * @return usuario encontrado o vacío
     */
    @Transactional(readOnly = true)
    public Optional<Usuario> findById(Long id) {
        if (id == null || id <= 0) {
            throw new ValidationException("ID de usuario inválido");
        }
        return usuarioRepository.findById(id);
    }

    /**
     * Busca un usuario activo por ID
     * @param id ID del usuario
     * @return usuario activo encontrado o vacío
     */
    @Transactional(readOnly = true)
    public Optional<Usuario> findActiveById(Long id) {
        return findById(id).filter(Usuario::isActivo);
    }

    /**
     * Busca un usuario por nombre de usuario
     * @param username nombre de usuario
     * @return usuario encontrado o vacío
     */
    @Transactional(readOnly = true)
    public Optional<Usuario> findByUsername(String username) {
        if (!StringUtils.hasText(username)) {
            throw new ValidationException("Nombre de usuario no puede estar vacío");
        }
        return usuarioRepository.findByUsername(username.trim());
    }

    /**
     * Busca un usuario por email
     * @param email email del usuario
     * @return usuario encontrado o vacío
     */
    @Transactional(readOnly = true)
    public Optional<Usuario> findByEmail(String email) {
        if (!StringUtils.hasText(email)) {
            throw new ValidationException("Email no puede estar vacío");
        }
        return usuarioRepository.findByEmail(email.trim());
    }

    /**
     * Crea un nuevo usuario con validaciones y encriptación de contraseña
     * @param usuario usuario a crear
     * @return usuario creado
     */
    public Usuario create(Usuario usuario) {
        validateUsuario(usuario);
        
        // Verificar que no exista el username
        if (usuarioRepository.findByUsername(usuario.getUsername()).isPresent()) {
            throw new IllegalStateException("El nombre de usuario ya existe");
        }
        
        // Verificar que no exista el email
        if (usuarioRepository.findByEmail(usuario.getEmail()).isPresent()) {
            throw new IllegalStateException("El email ya está registrado");
        }
        
        // Encriptar contraseña
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        
        // Establecer valores por defecto
        usuario.setActivo(true);
        
        return usuarioRepository.save(usuario);
    }

    /**
     * Actualiza un usuario existente
     * @param id ID del usuario
     * @param usuarioDatos datos actualizados
     * @return usuario actualizado
     */
    public Usuario update(Long id, Usuario usuarioDatos) {
        Usuario usuarioExistente = findById(id)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));
        
        validateUsuario(usuarioDatos);
        
        // Verificar username único (si cambió)
        if (!usuarioExistente.getUsername().equals(usuarioDatos.getUsername())) {
            if (usuarioRepository.findByUsername(usuarioDatos.getUsername()).isPresent()) {
                throw new IllegalStateException("El nombre de usuario ya existe");
            }
        }
        
        // Verificar email único (si cambió)
        if (!usuarioExistente.getEmail().equals(usuarioDatos.getEmail())) {
            if (usuarioRepository.findByEmail(usuarioDatos.getEmail()).isPresent()) {
                throw new IllegalStateException("El email ya está registrado");
            }
        }
        
        // Actualizar campos
        usuarioExistente.setUsername(usuarioDatos.getUsername());
        usuarioExistente.setEmail(usuarioDatos.getEmail());
        usuarioExistente.setRoles(usuarioDatos.getRoles());
        
        // Solo actualizar contraseña si se proporcionó una nueva
        if (StringUtils.hasText(usuarioDatos.getPassword())) {
            usuarioExistente.setPassword(passwordEncoder.encode(usuarioDatos.getPassword()));
        }
        
        return usuarioRepository.save(usuarioExistente);
    }

    /**
     * Desactiva un usuario (soft delete)
     * @param id ID del usuario
     */
    public void deactivate(Long id) {
        Usuario usuario = findById(id)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));
        
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    /**
     * Activa un usuario
     * @param id ID del usuario
     */
    public void activate(Long id) {
        Usuario usuario = findById(id)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));
        
        usuario.setActivo(true);
        usuarioRepository.save(usuario);
    }

    /**
     * Elimina un usuario permanentemente
     * @param id ID del usuario
     */
    public void deleteById(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new IllegalStateException("Usuario no encontrado");
        }
        usuarioRepository.deleteById(id);
    }

    /**
     * Cambia la contraseña de un usuario
     * @param id ID del usuario
     * @param nuevaPassword nueva contraseña
     */
    public void changePassword(Long id, String nuevaPassword) {
        if (!StringUtils.hasText(nuevaPassword) || nuevaPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("La contraseña debe tener al menos " + MIN_PASSWORD_LENGTH + " caracteres");
        }
        
        Usuario usuario = findById(id)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));
        
        usuario.setPassword(passwordEncoder.encode(nuevaPassword));
        usuarioRepository.save(usuario);
    }

    /**
     * Valida los datos de un usuario
     * @param usuario usuario a validar
     */
    private void validateUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new ValidationException("Usuario no puede ser nulo");
        }
        
        // Validar username
        if (!StringUtils.hasText(usuario.getUsername())) {
            throw new ValidationException("username", "Nombre de usuario es requerido");
        }
        if (!USERNAME_PATTERN.matcher(usuario.getUsername()).matches()) {
            throw new ValidationException("username", "Debe contener solo letras, números, puntos, guiones y guiones bajos (3-20 caracteres)");
        }
        
        // Validar email
        if (!StringUtils.hasText(usuario.getEmail())) {
            throw new ValidationException("email", "Email es requerido");
        }
        if (!EMAIL_PATTERN.matcher(usuario.getEmail()).matches()) {
            throw new ValidationException("email", "Formato de email inválido");
        }
        
        // Validar contraseña (solo si se proporciona)
        if (StringUtils.hasText(usuario.getPassword())) {
            if (usuario.getPassword().length() < MIN_PASSWORD_LENGTH) {
                throw new ValidationException("password", "Debe tener al menos " + MIN_PASSWORD_LENGTH + " caracteres");
            }
        }
    }

    /**
     * Verifica si un usuario existe
     * @param id ID del usuario
     * @return true si existe, false en caso contrario
     */
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return id != null && id > 0 && usuarioRepository.existsById(id);
    }

    /**
     * Cuenta el total de usuarios activos
     * @return número de usuarios activos
     */
    @Transactional(readOnly = true)
    public long countActiveUsers() {
        return usuarioRepository.findAll().stream()
                .filter(Usuario::isActivo)
                .count();
    }
}
