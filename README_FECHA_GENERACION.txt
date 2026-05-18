CAMBIO REALIZADO

Este reporte-service guarda reportes y genera reportes en tiempo real.

La fecha del reporte se guarda solo como fecha, sin hora, usando LocalDate.

Campo agregado/usado:
- fechaGeneracion

Columna en MySQL:
- fecha_generacion DATE

Endpoints principales:

1) Generar reporte en tiempo real y guardarlo:
GET http://localhost:8190/api/reportes-stock/stock-general

2) Ver reportes guardados:
GET http://localhost:8190/api/reportes-stock/guardados

3) Ver reporte guardado por ID:
GET http://localhost:8190/api/reportes-stock/guardados/1

4) Ver reportes guardados por producto:
GET http://localhost:8190/api/reportes-stock/guardados/producto/1

