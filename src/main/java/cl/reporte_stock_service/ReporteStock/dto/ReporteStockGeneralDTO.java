package cl.reporte_stock_service.ReporteStock.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReporteStockGeneralDTO {
    private Long productoId;
    private String nombreProducto;
    private Integer stock;
    private Integer stockMinimo;
    private String estadoStock;
}
