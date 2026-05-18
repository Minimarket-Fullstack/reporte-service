package cl.reporte_stock_service.ReporteStock.config;

import cl.reporte_stock_service.ReporteStock.model.ReporteStock;
import cl.reporte_stock_service.ReporteStock.repository.ReporteStockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ReporteStockRepository reporteStockRepository;

    @Override
    public void run(String... args) {
        if (reporteStockRepository.count() > 0) {
            log.info(">>> DataInitializer Reportes: La tabla ya tiene reportes, se omite la carga inicial");
            return;
        }

        log.info(">>> DataInitializer Reportes: Insertando reportes guardados de prueba...");

        crearReporte(1L, "Arroz grado 1", 5, 10, "BAJO_STOCK", "Producto con bajo stock. Revisar reposición.");
        crearReporte(2L, "Aceite vegetal 1L", 8, 15, "BAJO_STOCK", "Producto con bajo stock. Revisar reposición.");
        crearReporte(3L, "Leche entera 1L", 25, 10, "STOCK_EN_RANGO", "Producto con stock en rango.");
        crearReporte(4L, "Azúcar 1kg", 3, 8, "BAJO_STOCK", "Producto con bajo stock. Revisar reposición.");
        crearReporte(5L, "Fideos espagueti", 30, 12, "STOCK_EN_RANGO", "Producto con stock en rango.");

        log.info(">>> DataInitializer Reportes: Carga finalizada. {} reportes insertados correctamente.", reporteStockRepository.count());
    }

    private void crearReporte(Long productoId,
                              String nombreProducto,
                              Integer stockActual,
                              Integer stockMinimo,
                              String estadoUrgencia,
                              String mensajeAlerta) {

        ReporteStock reporte = new ReporteStock();
        reporte.setProductoId(productoId);
        reporte.setNombreProducto(nombreProducto);
        reporte.setStockActual(stockActual);
        reporte.setStockMinimo(stockMinimo);
        reporte.setEstadoUrgencia(estadoUrgencia);
        reporte.setFechaGeneracion(LocalDate.now());
        reporte.setMensajeAlerta(mensajeAlerta);

        reporteStockRepository.save(reporte);
    }
}
