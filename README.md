# Proyecto Camunda Seguros

Aplicación Java Spring Boot que utiliza **Camunda 7** para modelar y automatizar
procesos de una compañía de seguros: **emisión y suscripción de pólizas**,
**gestión de reclamaciones** y **renovación y fidelización de clientes**.  

Muchas interacciones del cliente se simulan mediante **links en correos**:
el sistema genera URLs que el usuario podría pulsar y que llaman a controladores
Spring, los cuales correlacionan mensajes o continúan el proceso en Camunda.  

---

## Estructura del proyecto

Carpetas principales:

- `src/main/java/com/proyecto/EmisionSuscripcionPolizas`  
  Lógica y delegates relacionados con la emisión de pólizas nuevas.  

- `src/main/java/com/proyecto/GestionarReclamaciones`  
  Delegates y controladores para el proceso de reclamaciones.  

- `src/main/java/com/proyecto/GestionarRenovacionFidelizacion`  
  Delegates para los procesos de renovación de pólizas y fidelización.  

- `src/main/resources/static.bpmn`  
  Modelos BPMN:
  - `Emisión y Suscripción de Pólizas.bpmn`
  - `Gestión de Reclamaciones.bpmn`
  - `Gestión de Renovaciones y Fidelización.bpmn`
  - `Gestión de Renovación Individual.bpmn`  

- `src/main/resources/static.dmn`  
  Tablas de decisión DMN:
  - `decidirAprobacionReclamacion.dmn`
  - `decidirDescuentoRenovacion.dmn`
  - `Reglas de Aprobación Automática.dmn`  

- `src/main/resources/static.form`  
  Formularios HTML/Camunda Form:
  - `elaborarCotizacion.form`, `generarContrato.form`, `negociarRetencion.form`, etc. (emisión)  
  - `elaborarInformeReclamacion.form`, `evaluarDanios.form`, `evaluarRiesgo.form`, `pagoTaller.form`, etc. (reclamaciones)  
  - Otros formularios como `archivarExpediente.form`, `registrarMotivo.html`, etc.  

---

## Procesos BPMN

### 1. Emisión y Suscripción de Pólizas

**Archivo:** `Emisión y Suscripción de Pólizas.bpmn`  

Objetivo: automatizar el alta de una nueva póliza pasando por cotización, evaluación del riesgo y firma del contrato.  

Flujo resumido:

1. **Solicitud de cotización**  
   - Se registra la solicitud mediante el formulario `elaborarCotizacion.form`.  
   - Se guardan datos del cliente y parámetros de la póliza solicitada.  

2. **Evaluación de riesgo**  
   - Tareas de usuario con formularios `evaluarRiesgo.form` y/o `evaluarDanios.form`.  
   - Opcionalmente se invoca la DMN `Reglas de Aprobación Automática.dmn` para aprobar o rechazar la póliza según criterios (edad, suma asegurada, etc.).  

3. **Negociación y emisión**  
   - Tarea de usuario `negociarRetencion.form` para ajustar condiciones.  
   - Generación del contrato a través de `generarContrato.form`.  
   - Se emite la póliza y se archiva el expediente con `archivarExpediente.form`.  

Todo este flujo queda registrado en Camunda y puede ser auditado fácilmente desde las herramientas del motor.  

---

### 2. Gestión de Reclamaciones

**Archivo:** `Gestión de Reclamaciones.bpmn`  

Objetivo: gestionar reclamaciones de siniestros desde el registro hasta la resolución final, incluyendo pagos al taller y notificaciones al cliente.  

Flujo resumido:

1. **Registro de reclamación**  
   - Formulario inicial (por ejemplo `elaborarInformeReclamacion.form`) donde se capturan:
     `numeroPoliza`, `nombreAsegurado`, `emailCliente`, `montoReclamacion`, etc.  

2. **Evaluar Reclamación (Business Rule Task)**  
   - Task que llama a la DMN `decidirAprobacionReclamacion.dmn`.  
   - El resultado se mapea como `singleResult` en `evaluacionReclamacion` y se extraen:
     - `reclamacionAprobada` (boolean)
     - `montoAprobado` (number)
     - `requiereSupervisor` (boolean)  

3. **Gateway de decisión**  
   - Si `reclamacionAprobada == true` → rama aprobada.  
   - Si `false` → rama de rechazo.  

4. **Rama aprobada**  
   - **Solicitud de pago de deducible al cliente**  
     - Service Task `Solicitar Pago de Deducible` (delegate `solicitarPagoDeducibleDelegate`).  
     - Construye un **link de pago** con parámetros `poliza`, `monto` y `processInstanceId`, por ejemplo:  
       `http://localhost:8080/api/reclamaciones/formulario-deducible?poliza=...&monto=...&processInstanceId=...`  
     - Ese link se envía al cliente en un correo simulado (se ve en los logs).  
   - **Confirmación de pago por link**  
     - Cuando el cliente pulsa el link (o se llama manualmente al endpoint), un controlador Spring
       correlaciona un **mensaje de pago realizado** con la instancia de proceso.  
   - **Pago al taller**  
     - Service Task con el formulario `pagoTaller.form` o delegate `enviarConfirmacionPagoTallerDelegate`.  
     - Se notifica al taller el monto pagado y la referencia.  
   - **Notificación de resolución al cliente**  
     - Service Task `Notificar Resolución de Reclamación` (delegate `notificarResolucionReclamacionDelegate`).  
     - Si está aprobada, indica el `montoIndemnizacion`; si está rechazada, se informa el motivo genérico.  

5. **Rama de rechazo**  
   - Service Task `Notificar Rechazo` que usa un correo estándar para informar al cliente.  

---

### 3. Gestión de Renovaciones y Fidelización

**Archivo:** `Gestión de Renovaciones y Fidelización.bpmn`  

Objetivo: enviar ofertas de renovación, aplicar descuentos y registrar la respuesta del cliente.  

Flujo resumido:

1. **Selección de pólizas a renovar**  
   - Inicio del proceso sobre una lista de pólizas próximas a vencer.  

2. **Cálculo de descuento de fidelización (DMN)**  
   - Business Rule Task que llama a `decidirDescuentoRenovacion.dmn`.  
   - Dependiendo de antigüedad, siniestralidad, etc., se calcula un porcentaje de descuento.  

3. **Envío de oferta de renovación**  
   - Service Task `EnviarOfertaRenovacionDelegate`.  
   - Genera un correo (en logs) con los detalles de la nueva prima y dos **links de respuesta**:
     - Link para **aceptar** la renovación.
     - Link para **rechazar** la renovación.  
   - Cada link llama a un endpoint diferente (por ejemplo `/renovaciones/aceptar?...` o `/renovaciones/rechazar?...`)
     que correlaciona un mensaje en el proceso.  

4. **Gestión de la respuesta del cliente por links**  
   - Si pulsa el link de aceptación → se registra la renovación y se puede disparar un subproceso
     de `Gestión de Renovación Individual.bpmn`.  
   - Si pulsa el link de rechazo → se marca la póliza como no renovada y el proceso termina.  

---

### 4. Gestión de Renovación Individual

**Archivo:** `Gestión de Renovación Individual.bpmn`  

Objetivo: manejar los pasos internos cuando un cliente ya aceptó la renovación de una póliza concreta.  

Flujo típico:

1. Verificar datos de la póliza y del cliente.  
2. Emitir la nueva póliza renovada (posible reuso de formularios de emisión).  
3. Archivar expediente y notificar al cliente el éxito de la renovación.  

---

## Decisiones DMN

### `decidirAprobacionReclamacion.dmn`

- Evalúa si una reclamación se aprueba o rechaza, y con qué monto.  
- Entradas: `montoReclamacion`, y otros criterios según la tabla.  
- Salidas: `reclamacionAprobada`, `montoAprobado`, `requiereSupervisor`.  

### `decidirDescuentoRenovacion.dmn`

- Calcula el % de descuento aplicable a una renovación según la fidelidad del cliente,
  número de siniestros, etc.  

### `Reglas de Aprobación Automática.dmn`

- Se puede usar en el proceso de **emisión** para aprobar automáticamente pólizas
  sencillas según reglas internas de la compañía.  

---

## Formularios (Camunda Forms / HTML)

En `src/main/resources/static.form` se encuentran los formularios que se vinculan a
tareas de usuario en los BPMN:

- **Emisión y suscripción**:  
  `elaborarCotizacion.form`, `evaluarRiesgo.form`, `evaluarDanios.form`,
  `negociarRetencion.form`, `generarContrato.form`, `archivarExpediente.form`, etc.  

- **Reclamaciones**:  
  `elaborarInformeReclamacion.form`, `evaluarDanios.form` (para el siniestro),
  `pagoTaller.form`, `archivar-expediente.html`, etc.  

Estos formularios permiten separar la capa de presentación (HTML/Camunda Form) de la
lógica de orquestación que está en los modelos BPMN.  

---

## Interacción del cliente mediante links

En lugar de construir una interfaz compleja, el proyecto simula el comportamiento real
de correos transaccionales de una aseguradora usando **links**:

- En la **solicitud de pago de deducible**, el correo incluye un link con los datos
  del proceso; al pulsarlo, se llama a un endpoint que confirma el pago y hace avanzar
  el flujo en Camunda.  

- En la **oferta de renovación**, el cliente recibe dos links (aceptar / rechazar);
  al elegir uno, el controlador correspondiente correlaciona el mensaje y se toma
  la ruta adecuada en el proceso BPMN.  

De esta forma se muestran claramente los conceptos de **eventos de mensaje** y
correlación de procesos sin necesidad de implementar un frontend completo.  

---

## Cómo ejecutar y probar

1. Requisitos:
   - Java 17+
   - Maven 3+
   - Base de datos configurada en `application.properties` (H2/MySQL).  

2. Comandos:
    - mvn clean package
    - mvn spring-boot:run

3. Pruebas:
    ## Cómo probar los procesos
  1. Arrancar la aplicación con:
  2. Desde los formularios o endpoints REST, ejecutar los siguientes escenarios:

- **Emisión y Suscripción de Pólizas**  
  Iniciar una cotización, completar los formularios y seguir el flujo hasta la emisión de la póliza y el archivado del expediente.

- **Gestión de Reclamaciones**  
  Registrar una reclamación, verificar el resultado de la decisión DMN (aprobada/rechazada) y observar los correos simulados en los logs, incluidos los links para continuar el proceso (pago de deducible, pago al taller, resolución final).

- **Gestión de Renovaciones y Fidelización**  
  Lanzar el proceso de renovación, revisar el descuento calculado por la DMN y probar los dos casos de respuesta del cliente usando los links de la oferta (aceptar y rechazar).

3. Comprobar en los logs de la aplicación que cada paso del proceso y cada decisión se ejecutan según lo esperado. 
---
