# orders-service

## Stack de tecnologias
- Java 17
- Spring Boot 4 (WebFlux)
- Spring Data MongoDB Reactive
- Spring gRPC (server)
- Akka Classic Actors
- Cloudhopper SMPP (SMS)
- Spring Boot Actuator
- Micrometer + Prometheus
- Log4j2
- Jakarta Validation

## Operaciones disponibles

### REST (base path: /api/orders-service)
- POST /orders
- GET /orders
- GET /orders?customerId=...
- GET /orders?orderId=...
- GET /orders/{id}
- PUT /orders/{id}
- DELETE /orders/{id}
- GET /orders/status?orderId=...
- GET /orders/count?from=...&to=...

### gRPC
- OrdersService.CreateOrder
  - Request: order_id, customer_id, customer_phone_number, items
  - Response: order_id, status

### Actuator
- GET /actuator/health
- GET /actuator/metrics
- GET /actuator/prometheus

## Requerimientos para levantar el ms
- Java 17
- MongoDB accesible desde la configuracion `app.mongodb.*`
- (Opcional) SMPP si se habilita el envio de SMS
- (Opcional) Cambiar puerto gRPC con `spring.grpc.server.port`

## Configuracion (application.yaml)
- app.mongodb.uri
- app.mongodb.database
- app.webflux.port
- app.smpp.enabled
- app.smpp.host
- app.smpp.port
- app.smpp.system-id
- app.smpp.password
- app.smpp.system-type
- app.smpp.source-address
- app.smpp.source-ton
- app.smpp.source-npi
- app.smpp.dest-ton
- app.smpp.dest-npi
- app.smpp.bind-timeout-millis
- app.smpp.request-timeout-millis

## Ejecucion
- ./gradlew bootRun

## Notas
- Las metricas expuestas en Prometheus son solo las personalizadas de los endpoints del controller.
- El actor procesa la orden creada por gRPC y envia SMS al finalizar si SMPP esta habilitado.
