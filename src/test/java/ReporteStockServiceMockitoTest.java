import cl.reporte_stock_service.ReporteStock.client.InventarioClient;
import cl.reporte_stock_service.ReporteStock.client.ProductoClient;
import cl.reporte_stock_service.ReporteStock.dto.ReporteStockResponseDTO;
import cl.reporte_stock_service.ReporteStock.model.ReporteStock;
import cl.reporte_stock_service.ReporteStock.repository.ReporteStockRepository;
import cl.reporte_stock_service.ReporteStock.service.ReporteStockService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import cl.reporte_stock_service.ReporteStock.dto.InventarioDTO;
import cl.reporte_stock_service.ReporteStock.dto.ProductoDTO;
import cl.reporte_stock_service.ReporteStock.dto.ReporteStockGeneralDTO;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReporteStockServiceMockitoTest {

    @Mock
    private InventarioClient inventarioClient;
    @Mock
    private ProductoClient productoClient;
    @Mock
    private ReporteStockRepository reporteStockRepository;

    @InjectMocks
    private ReporteStockService reporteStockService;

    @Test
    void listarReportesGuardados_deberiaRetornarReportes() {
        ReporteStock reporte = new ReporteStock(1L, 10L, "Arroz", 5, 10, "BAJO_STOCK", LocalDate.now(), "Producto con bajo stock");
        when(reporteStockRepository.findAll()).thenReturn(List.of(reporte));

        List<ReporteStockResponseDTO> resultado = reporteStockService.listarReportesGuardados();

        assertEquals(1, resultado.size());
        assertEquals("Arroz", resultado.get(0).getNombreProducto());
        verify(reporteStockRepository).findAll();
    }

    @Test
    void buscarReporteGuardadoPorId_deberiaRetornarReporte() {
        ReporteStock reporte = new ReporteStock(1L, 10L, "Arroz", 5, 10, "BAJO_STOCK", LocalDate.now(), "Producto con bajo stock");
        when(reporteStockRepository.findById(1L)).thenReturn(Optional.of(reporte));

        ReporteStockResponseDTO resultado = reporteStockService.buscarReporteGuardadoPorId(1L);

        assertEquals(1L, resultado.getId());
        assertEquals("BAJO_STOCK", resultado.getEstadoUrgencia());
        verify(reporteStockRepository).findById(1L);
    }

@Test
    void generarReporteGeneralStock_deberiaGenerarYGuardarReporte() {
        InventarioDTO inventario = new InventarioDTO(10L, null, 5, 10);
        ProductoDTO producto = new ProductoDTO(10L, "Arroz");
        when(inventarioClient.obtenerInventarioCompleto()).thenReturn(List.of(inventario));
        when(productoClient.obtenerProductoPorId(10L)).thenReturn(producto);
        when(reporteStockRepository.existsByProductoIdAndFechaGeneracionAndStockActual(eq(10L), any(LocalDate.class), eq(5))).thenReturn(false);

        List<ReporteStockGeneralDTO> resultado = reporteStockService.generarReporteGeneralStock();

        assertEquals(1, resultado.size());
        assertEquals("Arroz", resultado.get(0).getNombreProducto());
        assertEquals("BAJO_STOCK", resultado.get(0).getEstadoStock());
        verify(reporteStockRepository).save(any(ReporteStock.class));
    }

    @Test
    void generarReporteGeneralStock_deberiaLanzarExcepcionSiInventarioVacio() {
        when(inventarioClient.obtenerInventarioCompleto()).thenReturn(List.of());

        assertThrows(RuntimeException.class, () -> reporteStockService.generarReporteGeneralStock());
        verify(reporteStockRepository, never()).save(any(ReporteStock.class));
    }

    @Test
    void listarReportesPorProducto_deberiaRetornarReportesDelProducto() {
        ReporteStock reporte = new ReporteStock(1L, 10L, "Arroz", 5, 10, "BAJO_STOCK", LocalDate.now(), "Producto con bajo stock");
        when(reporteStockRepository.findByProductoId(10L)).thenReturn(List.of(reporte));

        List<ReporteStockResponseDTO> resultado = reporteStockService.listarReportesPorProducto(10L);

        assertEquals(1, resultado.size());
        assertEquals(10L, resultado.get(0).getProductoId());
        verify(reporteStockRepository).findByProductoId(10L);
    }

    @Test
    void buscarReporteGuardadoPorId_deberiaLanzarExcepcionSiNoExiste() {
        when(reporteStockRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> reporteStockService.buscarReporteGuardadoPorId(99L));
        verify(reporteStockRepository).findById(99L);
    }
}
