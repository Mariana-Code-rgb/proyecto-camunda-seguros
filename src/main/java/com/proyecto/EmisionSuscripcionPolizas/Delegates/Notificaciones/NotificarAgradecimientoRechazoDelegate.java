package com.proyecto.EmisionSuscripcionPolizas.Delegates.Notificaciones;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("notificarAgradecimientoRechazoDelegate")
public class NotificarAgradecimientoRechazoDelegate implements JavaDelegate {

    private static final Logger LOG = LoggerFactory.getLogger(NotificarAgradecimientoRechazoDelegate.class);

    @Override
    public void execute(DelegateExecution execution) throws Exception {
        String nombreCliente = (String) execution.getVariable("nombreCliente");

        LOG.info("═══════════════════════════════════════════════════════");
        LOG.info("💌 AGRADECIMIENTO Y RECHAZO ENVIADO");
        LOG.info("Cliente: {}", nombreCliente);
        LOG.info("Motivo: Cliente no aceptó la cotización");
        LOG.info("═══════════════════════════════════════════════════════");

        execution.setVariable("notificacionEnviada", true);
    }
}
