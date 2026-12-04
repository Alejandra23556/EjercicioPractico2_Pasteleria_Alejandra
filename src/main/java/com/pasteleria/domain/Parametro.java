package com.pasteleria.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "parametro")
public class Parametro implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_parametro")
    private Integer idParametro;

    @NotBlank
    @Column(nullable = false, unique = true, length = 40)
    private String clave;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String valor;

    @Column(length = 120)
    private String descripcion;
}