package cl.reporte_stock_service.ReporteStock.controller;

import cl.reporte_stock_service.ReporteStock.dto.InventarioDTO;
import cl.reporte_stock_service.ReporteStock.dto.ReporteStockGeneralDTO;
import cl.reporte_stock_service.ReporteStock.dto.ReporteStockResponseDTO;
import cl.reporte_stock_service.ReporteStock.service.ReporteStockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes-stock")
@RequiredArgsConstructor
public class ReporteStockController {

    private final ReporteStockService reporteStockService;

    // Reporte en tiempo real: consulta inventario y producto, devuelve el reporte y lo guarda en BD
    @GetMapping("/stock-general")
    public ResponseEntity<?> generarReporteGeneralStock() {
        List<ReporteStockGeneralDTO> reporte = reporteStockService.generarReporteGeneralStock();
        return ResponseEntity.ok(Map.of(
                "mensaje", "Reporte general de stock generado en tiempo real y guardado exitosamente",
                "reporte", reporte
        ));
    }

    @GetMapping("/inventario")
    public ResponseEntity<List<InventarioDTO>> listarInventarioDesdeInventario() {
        return ResponseEntity.ok(reporteStockService.listarInventarioDesdeInventario());
    }

    // Reportes guardados en la base de datos
    @GetMapping("/guardados")
    public ResponseEntity<List<ReporteStockResponseDTO>> listarReportesGuardados() {
        return ResponseEntity.ok(reporteStockService.listarReportesGuardados());
    }

    @GetMapping("/guardados/{id}")
    public ResponseEntity<ReporteStockResponseDTO> buscarReporteGuardadoPorId(@PathVariable Long id) {
        return ResponseEntity.ok(reporteStockService.buscarReporteGuardadoPorId(id));
    }

    @GetMapping("/guardados/producto/{productoId}")
    public ResponseEntity<List<ReporteStockResponseDTO>> listarReportesPorProducto(@PathVariable Long productoId) {
        return ResponseEntity.ok(reporteStockService.listarReportesPorProducto(productoId));
    }
}
