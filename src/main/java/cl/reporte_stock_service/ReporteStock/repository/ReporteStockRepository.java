package cl.reporte_stock_service.ReporteStock.repository;

import cl.reporte_stock_service.ReporteStock.model.ReporteStock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ReporteStockRepository extends JpaRepository<ReporteStock, Long> {
    List<ReporteStock> findByProductoId(Long productoId);

    boolean existsByProductoIdAndFechaGeneracionAndStockActual(Long productoId, LocalDate fechaGeneracion, Integer stockActual);
}
