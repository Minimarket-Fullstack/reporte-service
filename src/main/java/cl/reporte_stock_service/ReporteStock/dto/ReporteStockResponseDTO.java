package cl.reporte_stock_service.ReporteStock.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReporteStockResponseDTO {
    private Long id;
    private Long productoId;
    private String nombreProducto;
    private Integer stockActual;
    private Integer stockMinimo;
    private String estadoUrgencia;
    private LocalDate fechaGeneracion;
    private String mensajeAlerta;
}
