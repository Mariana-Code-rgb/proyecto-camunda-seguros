package com.proyecto.GestionarRenovacionFidelizacion.Delegates.Envios;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component("enviarConfirmacionRenovacionDelegate")
public class EnviarConfirmacionRenovacionDelegate implements JavaDelegate {

    private static final Logger LOGGER = Logger.getLogger(EnviarConfirmacionRenovacionDelegate.class.getName());

    @Override
    public void execute(DelegateExecution execution) throws Exception {
        LOGGER.info("=== Enviando Confirmación de Renovación ===");

        String numeroPoliza = (String) execution.getVariable("numeroPoliza");
        String nombreCliente = (String) execution.getVariable("nombreCliente");
        String emailCliente = (String) execution.getVariable("emailCliente");
        String numeroTransaccion = (String) execution.getVariable("numeroTransaccion");
        String fechaVigenciaDesde = (String) execution.getVariable("fechaVigenciaDesde");
        String fechaVigenciaHasta = (String) execution.getVariable("fechaVigenciaHasta");
        Double primaRenovada = (Double) execution.getVariable("primaRenovada");

        String mensaje = String.format(
                "Estimado/a %s,\n\n" +
                        "¡Su póliza %s ha sido renovada exitosamente!\n\n" +
                        "Detalles de la renovación:\n" +
                        "- Prima pagada: $%.2f\n" +
                        "- Transacción: %s\n" +
                        "- Vigencia: %s al %s\n\n" +
                        "Puede descargar su certificado de póliza renovada desde nuestro portal.\n\n" +
                        "Gracias por confiar en nosotros.\n\n" +
                        "Saludos,\nEquipo de Atención al Cliente",
                nombreCliente, numeroPoliza, primaRenovada, numeroTransaccion,
                fechaVigenciaDesde, fechaVigenciaHasta
        );

        LOGGER.info("Enviando confirmación a: " + emailCliente);
        LOGGER.info("Contenido:\n" + mensaje);

        // Aquí podrías generar y adjuntar el certificado de póliza en PDF
        // pdfService.generarCertificado(numeroPoliza);
        // mailService.sendWithAttachment(emailCliente, "Confirmación de Renovación", mensaje, certificado);

        execution.setVariable("confirmacionEnviada", true);
        execution.setVariable("fechaConfirmacion", java.time.LocalDateTime.now().toString());

        LOGGER.info("Confirmación de renovación enviada exitosamente");
    }
}
