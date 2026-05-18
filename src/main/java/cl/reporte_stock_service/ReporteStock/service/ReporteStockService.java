package cl.reporte_stock_service.ReporteStock.service;

import cl.reporte_stock_service.ReporteStock.client.InventarioClient;
import cl.reporte_stock_service.ReporteStock.client.ProductoClient;
import cl.reporte_stock_service.ReporteStock.dto.InventarioDTO;
import cl.reporte_stock_service.ReporteStock.dto.ProductoDTO;
import cl.reporte_stock_service.ReporteStock.dto.ReporteStockGeneralDTO;
import cl.reporte_stock_service.ReporteStock.dto.ReporteStockResponseDTO;
import cl.reporte_stock_service.ReporteStock.model.ReporteStock;
import cl.reporte_stock_service.ReporteStock.repository.ReporteStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteStockService {

    private final InventarioClient inventarioClient;
    private final ProductoClient productoClient;
    private final ReporteStockRepository reporteStockRepository;

    // Genera reporte en tiempo real y además guarda el reporte en la BD
    public List<ReporteStockGeneralDTO> generarReporteGeneralStock() {
        List<InventarioDTO> inventarios = obtenerInventarios();

        List<ReporteStockGeneralDTO> reporte = inventarios.stream()
                .map(this::convertirAReporteGeneralDTO)
                .collect(Collectors.toList());

        guardarReportesGenerados(reporte);

        return reporte;
    }

    public List<InventarioDTO> listarInventarioDesdeInventario() {
        return obtenerInventarios();
    }

    public List<ReporteStockResponseDTO> listarReportesGuardados() {
        return reporteStockRepository.findAll()
                .stream()
                .map(this::convertirAResponseDTO)
                .collect(Collectors.toList());
    }

    public List<ReporteStockResponseDTO> listarReportesPorProducto(Long productoId) {
        return reporteStockRepository.findByProductoId(productoId)
                .stream()
                .map(this::convertirAResponseDTO)
                .collect(Collectors.toList());
    }

    public ReporteStockResponseDTO buscarReporteGuardadoPorId(Long id) {
        ReporteStock reporte = reporteStockRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reporte no encontrado con ID: " + id));

        return convertirAResponseDTO(reporte);
    }

    private List<InventarioDTO> obtenerInventarios() {
        List<InventarioDTO> inventarios = inventarioClient.obtenerInventarioCompleto();

        if (inventarios == null || inventarios.isEmpty()) {
            throw new RuntimeException("No existen productos registrados en inventario para generar el reporte");
        }

        return inventarios.stream()
                .map(this::agregarNombreProducto)
                .collect(Collectors.toList());
    }

    private InventarioDTO agregarNombreProducto(InventarioDTO inventario) {
        ProductoDTO producto = productoClient.obtenerProductoPorId(inventario.getProductoId());

        String nombreProducto = producto != null && producto.getNombre() != null
                ? producto.getNombre()
                : "Producto ID " + inventario.getProductoId();

        return new InventarioDTO(
                inventario.getProductoId(),
                nombreProducto,
                inventario.getStock(),
                inventario.getStockMinimo()
        );
    }

    private ReporteStockGeneralDTO convertirAReporteGeneralDTO(InventarioDTO inventario) {
        return new ReporteStockGeneralDTO(
                inventario.getProductoId(),
                obtenerNombreProducto(inventario),
                inventario.getStock(),
                inventario.getStockMinimo(),
                calcularEstadoStock(inventario)
        );
    }

    private void guardarReportesGenerados(List<ReporteStockGeneralDTO> reportes) {
        LocalDate fechaActual = LocalDate.now();

        for (ReporteStockGeneralDTO dto : reportes) {
            boolean yaExiste = reporteStockRepository.existsByProductoIdAndFechaGeneracionAndStockActual(
                    dto.getProductoId(),
                    fechaActual,
                    dto.getStock()
            );

            if (!yaExiste) {
                ReporteStock reporte = new ReporteStock();
                reporte.setProductoId(dto.getProductoId());
                reporte.setNombreProducto(dto.getNombreProducto());
                reporte.setStockActual(dto.getStock());
                reporte.setStockMinimo(dto.getStockMinimo());
                reporte.setEstadoUrgencia(dto.getEstadoStock());
                reporte.setFechaGeneracion(fechaActual);
                reporte.setMensajeAlerta(generarMensajeAlerta(dto));

                reporteStockRepository.save(reporte);
            }
        }
    }

    private String generarMensajeAlerta(ReporteStockGeneralDTO dto) {
        if ("BAJO_STOCK".equalsIgnoreCase(dto.getEstadoStock())) {
            return "Producto con bajo stock. Revisar reposición.";
        }

        if ("SIN_INFORMACION".equalsIgnoreCase(dto.getEstadoStock())) {
            return "Producto sin información completa de stock.";
        }

        return "Producto con stock en rango.";
    }

    private ReporteStockResponseDTO convertirAResponseDTO(ReporteStock reporte) {
        return new ReporteStockResponseDTO(
                reporte.getId(),
                reporte.getProductoId(),
                reporte.getNombreProducto(),
                reporte.getStockActual(),
                reporte.getStockMinimo(),
                reporte.getEstadoUrgencia(),
                reporte.getFechaGeneracion(),
                reporte.getMensajeAlerta()
        );
    }

    private String obtenerNombreProducto(InventarioDTO inventario) {
        if (inventario.getNombreProducto() != null && !inventario.getNombreProducto().isBlank()) {
            return inventario.getNombreProducto();
        }
        return "Producto ID " + inventario.getProductoId();
    }

    private String calcularEstadoStock(InventarioDTO inventario) {
        Integer stock = inventario.getStock();
        Integer stockMinimo = inventario.getStockMinimo();

        if (stock == null || stockMinimo == null) {
            return "SIN_INFORMACION";
        }

        if (stock < stockMinimo) {
            return "BAJO_STOCK";
        }

        return "STOCK_EN_RANGO";
    }
}
