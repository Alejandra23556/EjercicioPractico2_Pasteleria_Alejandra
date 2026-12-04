package com.pasteleria.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioAdminForm {

    private Integer idUsuario;

    @NotBlank(message = "El usuario es obligatorio")
    @Size(min = 4, max = 30)
    private String username;

    @Size(max = 64)
    private String password;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 40)
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 60)
    private String apellidos;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingrese un correo valido")
    @Size(max = 75)
    private String correo;

    private boolean activo = true;

    @NotEmpty(message = "Debe seleccionar al menos un rol")
    private Set<Integer> roles = new HashSet<>();

}