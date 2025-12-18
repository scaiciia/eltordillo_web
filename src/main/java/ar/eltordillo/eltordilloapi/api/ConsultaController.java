package ar.eltordillo.eltordilloapi.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.eltordillo.eltordilloapi.dto.ConsultaDto;
import ar.eltordillo.eltordilloapi.service.ConsultaService;
import ar.eltordillo.eltordilloapi.service.ConsultaService.ConsultaError;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/v1/api")
public class ConsultaController {

    @Autowired
    private ConsultaService consultaService;

    @PostMapping("/")
    public ResponseEntity<String> enviarConsulta(@RequestBody ConsultaDto consulta) {
        return consultaService.enviarConsulta(consulta.getNombre(), consulta.getEmail(), consulta.getMensaje())
            .fold(this::leftConsulta, this::rightConsulta);
    }
    
    private ResponseEntity<String> leftConsulta(ConsultaError error) {
        return ResponseEntity.status(400).body(switch (error) {
            case EMAIL_INVALID -> "El email es invalido.";
            case EMAIL_NULL -> "El email no puede ser nulo o vacio.";
            case MENSAJE_NULL -> "El mensaje no puede ser nulo o vacio.";
            case NOMBRE_NULL -> "El nombre no puede ser nulo o vacio.";
            case UNEXPECTED_ERROR -> "Error inesperado al enviar la consulta.";
            default -> "";
        });
    }

    private ResponseEntity<String> rightConsulta(Boolean result) {
        return ResponseEntity.ok("Consulta enviada correctamente.");
    }    

}
