# reporte-service
Microservicio encargado de generar reportes de stock. Consulta información desde inventario y producto, genera reportes generales y guarda reportes históricos.
## Puerto
```
8190
```
## Tecnologías
- Java 21
- Spring Boot
- Spring Data JPA
- MySQL
- Eureka Client
- Swagger/OpenAPI
- HATEOAS
- Mockito/JUnit
- Docker
- Railway

## Base de datos
```
db_minimarket
```
## Endpoints V1
```
GET /api/v1/reportes-stock/stock-general
GET /api/v1/reportes-stock/inventario
GET /api/v1/reportes-stock/guardados
GET /api/v1/reportes-stock/guardados/{id}
GET /api/v1/reportes-stock/guardados/producto/{productoId}
```
## Endpoints V2 HATEOAS
```
GET /api/v2/reportes-stock/stock-general
GET /api/v2/reportes-stock/inventario
GET /api/v2/reportes-stock/guardados
GET /api/v2/reportes-stock/guardados/{id}
GET /api/v2/reportes-stock/guardados/producto/{productoId}
```
## Swagger
```
http://localhost:8190/doc/swagger-ui.html
```
## Ejemplo JSON
```json
{
  "productoId": 1,
  "nombreProducto": "Arroz",
  "stock": 5,
  "stockMinimo": 10,
  "estadoStock": "BAJO_STOCK"
}
```
## Ejecutar pruebas
```bash
mvn test
```
## Ejecutar localmente
```bash
mvn spring-boot:run
```
## Configuración Railway
```properties
server.port=${PORT:8190}
```
Variables recomendadas:

```properties
SPRING_DATASOURCE_URL=jdbc:mysql://HOST:PORT/railway?serverTimezone=UTC&allowPublicKeyRetrieval=true&useSSL=false
SPRING_DATASOURCE_USERNAME=TU_USUARIO
SPRING_DATASOURCE_PASSWORD=TU_PASSWORD
EUREKA_CLIENT_ENABLED=false
```
