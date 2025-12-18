package ar.eltordillo.eltordilloapi.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.spencerwi.either.Either;

import ar.eltordillo.eltordilloapi.utils.EmailUtils;
import ar.eltordillo.eltordilloapi.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ConsultaService {

    @Autowired
    private JavaMailSender mailSender;

    public Either<ConsultaError, Boolean> enviarConsulta(String nombre, String email, String mensaje) {
        if (EmailUtils.isNullOrEmpty(email)) {
            log.info("El email es nulo o vacio");
            return Either.left(ConsultaError.EMAIL_NULL);
        }

        if (StringUtils.isNullOrEmpty(nombre)) {
            log.info("El nombre es nulo o vacio");
            return Either.left(ConsultaError.NOMBRE_NULL);
        }

        if (StringUtils.isNullOrEmpty(mensaje)) {
            log.info("El mensaje es nulo o vacio");
            return Either.left(ConsultaError.MENSAJE_NULL);
        }

        if (!EmailUtils.isValidEmail(email)) {
            log.info("El mail es invalido: {}", email);
            return Either.left(ConsultaError.EMAIL_INVALID);
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(email);
            message.setTo("eltordilloarrecifes@gmail.com");
            message.setSubject("Consulta de " + nombre);
            message.setText(mensaje);

            mailSender.send(message);

            return Either.right(true);
        } catch (Exception e) {
            log.error("Error inesperado al enviar la consulta: {}", e.getMessage());
            return Either.left(ConsultaError.UNEXPECTED_ERROR);
        }
        
    }

    public enum ConsultaError {
        EMAIL_NULL,
        NOMBRE_NULL,
        MENSAJE_NULL,
        EMAIL_INVALID,
        UNEXPECTED_ERROR
    }

}
