package com.proyecto.EmisionSuscripcionPolizas.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.util.Map;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Autowired
    private Environment env;

    private final DecimalFormat money = new DecimalFormat("#,##0.00");

    private String loadTemplate(String templateName, Map<String, String> variables) throws Exception {
        Path path = Path.of("src/main/resources/templates", templateName);
        String html = Files.readString(path, StandardCharsets.UTF_8);
        for (Map.Entry<String, String> e : variables.entrySet()) {
            html = html.replace("{{" + e.getKey() + "}}", e.getValue());
        }
        return html;
    }

    private String baseUrl() {
        return env.getProperty("app.base-url", "http://localhost:8080");
    }

    public void sendCotizacionEmail(
            String to,
            String nombreCliente,
            String tipoProducto,
            Double primaAnual,
            Double montoAsegurado,
            String processInstanceId) {

        try {
            String aceptarUrl  = "%s/api/respuesta-cliente?processId=%s&acepta=true"
                    .formatted(baseUrl(), processInstanceId);
            String rechazarUrl = "%s/api/respuesta-cliente?processId=%s&acepta=false"
                    .formatted(baseUrl(), processInstanceId);

            String subject = "Tu cotización está lista ✔";
            String html = """
          <html><body style='font-family:Arial'>
            <h2>Hola %s,</h2>
            <p>Te enviamos la cotización solicitada:</p>
            <ul>
              <li><b>Producto:</b> %s</li>
              <li><b>Prima anual:</b> $%s</li>
              <li><b>Monto asegurado:</b> $%s</li>
            </ul>
            <p>¿Deseas continuar?</p>
            <a href="%s" style="background:#4CAF50;color:white;padding:10px 20px;text-decoration:none;border-radius:4px">✅&nbsp;Aceptar</a>
            &nbsp;&nbsp;
            <a href="%s" style="background:#f44336;color:white;padding:10px 20px;text-decoration:none;border-radius:4px">❌&nbsp;Rechazar</a>
            <p style='margin-top:40px;font-size:12px;color:#888'>Este enlace expira cuando completes tu respuesta.</p>
          </body></html>
          """.formatted(
                    nombreCliente, tipoProducto,
                    money.format(primaAnual), money.format(montoAsegurado),
                    aceptarUrl, rechazarUrl
            );

            if (mailSender == null) {
                log.warn("Email no configurado (JavaMailSender es null). Omitiendo envío. Subject='{}' To={}", subject, to);
                log.info("PREVIEW EMAIL HTML:\n{}", html);
                return;
            }

            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, "utf-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(mime);

            log.info("✅ Email enviado a {}", to);

        } catch (Exception e) {
            // No romper el flujo de proceso
            log.error("❌ Error enviando email (se ignora para no fallar la tarea): {}", e.getMessage(), e);
        }
    }

    public void sendHtmlMail(String to, String subject, String html) {
        try {
            if (mailSender == null) {
                log.warn("Email no configurado. Omitiendo envío. Subject='{}' To={}", subject, to);
                log.info("PREVIEW EMAIL HTML:\n{}", html);
                return;
            }
            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, "utf-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(mime);
            log.info("✅ Email enviado a {}", to);
        } catch (Exception e) {
            log.error("❌ Error enviando email: {}", e.getMessage(), e);
        }
    }
}
