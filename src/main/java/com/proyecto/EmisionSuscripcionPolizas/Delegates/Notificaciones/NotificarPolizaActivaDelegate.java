package com.proyecto.EmisionSuscripcionPolizas.Delegates.Notificaciones;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("notificarPolizaActivaDelegate")
public class NotificarPolizaActivaDelegate implements JavaDelegate {

    private static final Logger LOG = LoggerFactory.getLogger(NotificarPolizaActivaDelegate.class);

    @Override
    public void execute(DelegateExecution execution) throws Exception {
        // Variables que vienen del proceso
        String numeroContrato = (String) execution.getVariable("numeroContrato");
        String nombreCliente  = (String) execution.getVariable("nombreCliente");
        String numeroPoliza   = (String) execution.getVariable("numeroPoliza");
        String estadoPoliza   = (String) execution.getVariable("estadoPoliza");
        String fechaActivacion = (String) execution.getVariable("fechaActivacion");

        // Opcional: si manejas correo / teléfono del cliente en variables de proceso
        String emailCliente   = (String) execution.getVariable("emailCliente");
        String telefonoCliente = (String) execution.getVariable("telefonoCliente");

        LOG.info("═══════════════════════════════════════════════════════");
        LOG.info("📨 NOTIFICACIÓN DE PÓLIZA ACTIVA");
        LOG.info("Cliente: {}", nombreCliente);
        LOG.info("Contrato: {}", numeroContrato);
        LOG.info("Número de Póliza: {}", numeroPoliza);
        LOG.info("Estado de la póliza: {}", estadoPoliza);
        LOG.info("Fecha de activación: {}", fechaActivacion);

        if (emailCliente != null) {
            LOG.info("Notificando por email a: {}", emailCliente);
        } else {
            LOG.info("No se encontró email del cliente en las variables del proceso.");
        }

        if (telefonoCliente != null) {
            LOG.info("Notificando por SMS/WhatsApp al teléfono: {}", telefonoCliente);
        } else {
            LOG.info("No se encontró teléfono del cliente en las variables del proceso.");
        }

        LOG.info("Resultado de la notificación: SIMULADA / OK");
        LOG.info("═══════════════════════════════════════════════════════");

        // Marcar en el proceso que la notificación fue realizada
        execution.setVariable("notificacionPolizaActivaEnviada", true);
        execution.setVariable("fechaNotificacionPolizaActiva", java.time.LocalDateTime.now().toString());
    }
}
