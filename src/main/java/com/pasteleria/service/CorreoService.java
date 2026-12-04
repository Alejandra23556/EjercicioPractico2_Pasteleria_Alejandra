package com.pasteleria.service;

public interface CorreoService {

    void enviarCorreo(
            String destinatario,
            String asunto,
            String contenido);

    void enviarCorreoActivacion(
            String destinatario,
            String nombre,
            String token);
}