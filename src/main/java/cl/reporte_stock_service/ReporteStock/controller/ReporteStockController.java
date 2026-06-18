package cl.reporte_stock_service.ReporteStock.controller;

import cl.reporte_stock_service.ReporteStock.dto.InventarioDTO;
import cl.reporte_stock_service.ReporteStock.dto.ReporteStockGeneralDTO;
import cl.reporte_stock_service.ReporteStock.dto.ReporteStockResponseDTO;
import cl.reporte_stock_service.ReporteStock.service.ReporteStockService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping({"/api/v1/reportes-stock", "/api/reportes-stock"})
@RequiredArgsConstructor
public class ReporteStockController {

    private final ReporteStockService reporteStockService;

    @Value("${inventario.service.url}")
    private String inventarioServiceUrl;

    @Value("${inventario.public.url:${inventario.service.url}}")
    private String inventarioPublicUrl;

    @Value("${producto.service.url}")
    private String productoServiceUrl;

    @Value("${producto.public.url:${producto.service.url}}")
    private String productoPublicUrl;

    // Reporte en tiempo real: consulta inventario y producto, devuelve el reporte y lo guarda en BD
    @GetMapping("/stock-general")
    public ResponseEntity<?> generarReporteGeneralStock() {
        List<EntityModel<ReporteStockGeneralDTO>> reporte = reporteStockService.generarReporteGeneralStock()
                .stream()
                .map(this::agregarLinksReporteGeneral)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<ReporteStockGeneralDTO>> reporteConLinks = CollectionModel.of(reporte);
        reporteConLinks.add(linkTo(methodOn(ReporteStockController.class).generarReporteGeneralStock()).withSelfRel());
        reporteConLinks.add(Link.of(inventarioPublicUrl).withRel("inventario-service"));
        reporteConLinks.add(Link.of(productoPublicUrl).withRel("producto-service"));

        return ResponseEntity.ok(Map.of(
                "mensaje", "Reporte general de stock generado en tiempo real y guardado exitosamente",
                "reporte", reporteConLinks
        ));
    }

    @GetMapping("/inventario")
    public ResponseEntity<CollectionModel<EntityModel<InventarioDTO>>> listarInventarioDesdeInventario() {
        List<EntityModel<InventarioDTO>> inventario = reporteStockService.listarInventarioDesdeInventario()
                .stream()
                .map(this::agregarLinksInventario)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<InventarioDTO>> respuesta = CollectionModel.of(inventario);
        respuesta.add(linkTo(methodOn(ReporteStockController.class).listarInventarioDesdeInventario()).withSelfRel());
        respuesta.add(Link.of(inventarioPublicUrl).withRel("inventario-service"));
        return ResponseEntity.ok(respuesta);
    }

    // Reportes guardados en la base de datos
    @GetMapping("/guardados")
    public ResponseEntity<CollectionModel<EntityModel<ReporteStockResponseDTO>>> listarReportesGuardados() {
        List<EntityModel<ReporteStockResponseDTO>> reportes = reporteStockService.listarReportesGuardados()
                .stream()
                .map(this::agregarLinksReporteGuardado)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<ReporteStockResponseDTO>> respuesta = CollectionModel.of(reportes);
        respuesta.add(linkTo(methodOn(ReporteStockController.class).listarReportesGuardados()).withSelfRel());
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/guardados/{id}")
    public ResponseEntity<EntityModel<ReporteStockResponseDTO>> buscarReporteGuardadoPorId(@PathVariable Long id) {
        return ResponseEntity.ok(agregarLinksReporteGuardado(reporteStockService.buscarReporteGuardadoPorId(id)));
    }

    @GetMapping("/guardados/producto/{productoId}")
    public ResponseEntity<CollectionModel<EntityModel<ReporteStockResponseDTO>>> listarReportesPorProducto(@PathVariable Long productoId) {
        List<EntityModel<ReporteStockResponseDTO>> reportes = reporteStockService.listarReportesPorProducto(productoId)
                .stream()
                .map(this::agregarLinksReporteGuardado)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<ReporteStockResponseDTO>> respuesta = CollectionModel.of(reportes);
        respuesta.add(linkTo(methodOn(ReporteStockController.class).listarReportesPorProducto(productoId)).withSelfRel());
        respuesta.add(Link.of(productoPublicUrl + "/" + productoId).withRel("producto"));
        return ResponseEntity.ok(respuesta);
    }

    private EntityModel<ReporteStockGeneralDTO> agregarLinksReporteGeneral(ReporteStockGeneralDTO dto) {
        EntityModel<ReporteStockGeneralDTO> model = EntityModel.of(dto);
        model.add(linkTo(methodOn(ReporteStockController.class).generarReporteGeneralStock()).withSelfRel());

        if (dto.getProductoId() != null) {
            model.add(Link.of(productoPublicUrl + "/" + dto.getProductoId()).withRel("producto"));
            model.add(linkTo(methodOn(ReporteStockController.class).listarReportesPorProducto(dto.getProductoId())).withRel("reportes-guardados-producto"));
        }

        model.add(Link.of(inventarioPublicUrl).withRel("inventario"));
        return model;
    }

    private EntityModel<InventarioDTO> agregarLinksInventario(InventarioDTO dto) {
        EntityModel<InventarioDTO> model = EntityModel.of(dto);
        model.add(linkTo(methodOn(ReporteStockController.class).listarInventarioDesdeInventario()).withSelfRel());

        if (dto.getProductoId() != null) {
            model.add(Link.of(productoPublicUrl + "/" + dto.getProductoId()).withRel("producto"));
            model.add(linkTo(methodOn(ReporteStockController.class).listarReportesPorProducto(dto.getProductoId())).withRel("reportes-guardados-producto"));
        }

        model.add(Link.of(inventarioPublicUrl).withRel("inventario-service"));
        return model;
    }

    private EntityModel<ReporteStockResponseDTO> agregarLinksReporteGuardado(ReporteStockResponseDTO dto) {
        EntityModel<ReporteStockResponseDTO> model = EntityModel.of(dto);

        if (dto.getId() != null) {
            model.add(linkTo(methodOn(ReporteStockController.class).buscarReporteGuardadoPorId(dto.getId())).withSelfRel());
        }

        model.add(linkTo(methodOn(ReporteStockController.class).listarReportesGuardados()).withRel("reportes-guardados"));

        if (dto.getProductoId() != null) {
            model.add(Link.of(productoPublicUrl + "/" + dto.getProductoId()).withRel("producto"));
            model.add(linkTo(methodOn(ReporteStockController.class).listarReportesPorProducto(dto.getProductoId())).withRel("reportes-guardados-producto"));
        }

        return model;
    }
}
