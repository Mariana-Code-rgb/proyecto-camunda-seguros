package com.proyecto.EmisionSuscripcionPolizas.Delegates.Notificaciones;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("notificarRechazoDelegate")
public class NotificarRechazoDelegate implements JavaDelegate {

    private static final Logger LOG = LoggerFactory.getLogger(NotificarRechazoDelegate.class);

    @Override
    public void execute(DelegateExecution execution) throws Exception {
        String nombreCliente = (String) execution.getVariable("nombreCliente");
        String observaciones = (String) execution.getVariable("observaciones");

        LOG.info("═══════════════════════════════════════════════════════");
        LOG.info("❌ NOTIFICACIÓN DE RECHAZO DE SUSCRIPCIÓN");
        LOG.info("Cliente: {}", nombreCliente);
        LOG.info("Observaciones: {}", observaciones);
        LOG.info("═══════════════════════════════════════════════════════");

        execution.setVariable("notificacionRechazoEnviada", true);
    }
}
