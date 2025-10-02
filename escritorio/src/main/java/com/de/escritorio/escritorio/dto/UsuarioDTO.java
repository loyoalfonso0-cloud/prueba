package com.de.escritorio.escritorio.dto;

import com.de.escritorio.escritorio.model.Role;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.Set;

/**
 * DTO para transferencia de datos de Usuario
 * Excluye información sensible como contraseñas
 */
public class UsuarioDTO {
    
    private Long id;
    
    @NotBlank(message = "Nombre de usuario es requerido")
    @Size(min = 3, max = 20, message = "Nombre de usuario debe tener entre 3 y 20 caracteres")
    private String username;
    
    @NotBlank(message = "Email es requerido")
    @Email(message = "Formato de email inválido")
    @Size(max = 50, message = "Email no puede exceder 50 caracteres")
    private String email;
    
    private Set<Role> roles;
    private boolean activo;
    
    public UsuarioDTO() {}
    
    public UsuarioDTO(Long id, String username, String email, Set<Role> roles, boolean activo) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.roles = roles;
        this.activo = activo;
    }
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public Set<Role> getRoles() { return roles; }
    public void setRoles(Set<Role> roles) { this.roles = roles; }
    
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
