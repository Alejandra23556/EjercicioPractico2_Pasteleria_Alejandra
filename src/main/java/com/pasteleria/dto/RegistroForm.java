package com.pasteleria.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistroForm {

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 4, max = 30,
            message = "El usuario debe tener entre 4 y 30 caracteres")
    private String username;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 40,
            message = "El nombre no puede superar 40 caracteres")
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 60,
            message = "Los apellidos no pueden superar 60 caracteres")
    private String apellidos;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingrese un correo electrónico válido")
    @Size(max = 75,
            message = "El correo no puede superar 75 caracteres")
    private String correo;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 64,
            message = "La contraseña debe tener entre 8 y 64 caracteres")
    private String password;

    @NotBlank(message = "Debe confirmar la contraseña")
    private String confirmarPassword;
}