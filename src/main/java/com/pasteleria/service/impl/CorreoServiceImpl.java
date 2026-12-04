package com.pasteleria.service.impl;

import com.pasteleria.service.CorreoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class CorreoServiceImpl implements CorreoService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remitente;

    @Value("${app.url:http://localhost:8087}")
    private String urlAplicacion;

    public CorreoServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void enviarCorreo(
            String destinatario,
            String asunto,
            String contenido) {

        SimpleMailMessage mensaje = new SimpleMailMessage();

        mensaje.setFrom(remitente);
        mensaje.setTo(destinatario);
        mensaje.setSubject(asunto);
        mensaje.setText(contenido);

        mailSender.send(mensaje);
    }

    @Override
    public void enviarCorreoActivacion(
            String destinatario,
            String nombre,
            String token) {

        String enlace = urlAplicacion
                + "/registro/activar?token=" + token;

        String asunto = "Activa tu cuenta - Dulce Antojo";

        String contenido = "Hola, " + nombre + ":\n\n"
                + "Gracias por registrarte en Dulce Antojo.\n\n"
                + "Para activar tu cuenta, ingresa al siguiente enlace:\n\n"
                + enlace + "\n\n"
                + "Una vez activada, podrás iniciar sesión "
                + "y realizar tus pedidos.\n\n"
                + "Si no solicitaste este registro, "
                + "puedes ignorar este correo.\n\n"
                + "Saludos,\n"
                + "Equipo de Dulce Antojo.";

        enviarCorreo(destinatario, asunto, contenido);
    }
}