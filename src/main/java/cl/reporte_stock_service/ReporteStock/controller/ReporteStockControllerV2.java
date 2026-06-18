package cl.reporte_stock_service.ReporteStock.controller;

import cl.reporte_stock_service.ReporteStock.assemblers.ReporteStockModelAssembler;
import cl.reporte_stock_service.ReporteStock.dto.InventarioDTO;
import cl.reporte_stock_service.ReporteStock.dto.ReporteStockGeneralDTO;
import cl.reporte_stock_service.ReporteStock.dto.ReporteStockResponseDTO;
import cl.reporte_stock_service.ReporteStock.service.ReporteStockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.MediaTypes;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v2/reportes-stock")
@RequiredArgsConstructor
@Tag(name = "Reportes Stock HATEOAS", description = "Endpoints de reportes de stock con enlaces HATEOAS")
public class ReporteStockControllerV2 {

    private final ReporteStockService reporteStockService;
    private final ReporteStockModelAssembler assembler;

    @Value("${inventario.service.url}")
    private String inventarioServiceUrl;

    @Value("${inventario.public.url:${inventario.service.url}}")
    private String inventarioPublicUrl;

    @Value("${producto.service.url}")
    private String productoServiceUrl;

    @Value("${producto.public.url:${producto.service.url}}")
    private String productoPublicUrl;

    @GetMapping(value = "/stock-general", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Generar reporte general de stock con HATEOAS")
    public CollectionModel<EntityModel<ReporteStockGeneralDTO>> generarReporteGeneralStock() {
        List<EntityModel<ReporteStockGeneralDTO>> reporte = reporteStockService.generarReporteGeneralStock().stream()
                .map(this::agregarLinksReporteGeneral)
                .collect(Collectors.toList());

        return CollectionModel.of(reporte,
                linkTo(methodOn(ReporteStockControllerV2.class).generarReporteGeneralStock()).withSelfRel(),
                linkTo(methodOn(ReporteStockControllerV2.class).listarReportesGuardados()).withRel("reportes-guardados"),
                Link.of(inventarioPublicUrl).withRel("inventario-service"),
                Link.of(productoPublicUrl).withRel("producto-service"));
    }

    @GetMapping(value = "/inventario", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Listar inventario desde inventario-service con HATEOAS")
    public CollectionModel<EntityModel<InventarioDTO>> listarInventarioDesdeInventario() {
        List<EntityModel<InventarioDTO>> inventario = reporteStockService.listarInventarioDesdeInventario().stream()
                .map(this::agregarLinksInventario)
                .collect(Collectors.toList());

        return CollectionModel.of(inventario,
                linkTo(methodOn(ReporteStockControllerV2.class).listarInventarioDesdeInventario()).withSelfRel(),
                Link.of(inventarioPublicUrl).withRel("inventario-service"));
    }

    @GetMapping(value = "/guardados", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Listar reportes guardados con HATEOAS")
    public CollectionModel<EntityModel<ReporteStockResponseDTO>> listarReportesGuardados() {
        List<EntityModel<ReporteStockResponseDTO>> reportes = reporteStockService.listarReportesGuardados().stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(reportes,
                linkTo(methodOn(ReporteStockControllerV2.class).listarReportesGuardados()).withSelfRel(),
                linkTo(methodOn(ReporteStockControllerV2.class).generarReporteGeneralStock()).withRel("stock-general"),
                Link.of(productoPublicUrl).withRel("producto-service"));
    }

    @GetMapping(value = "/guardados/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Buscar reporte guardado por ID con HATEOAS")
    public EntityModel<ReporteStockResponseDTO> buscarReporteGuardadoPorId(@PathVariable Long id) {
        return assembler.toModel(reporteStockService.buscarReporteGuardadoPorId(id));
    }

    @GetMapping(value = "/guardados/producto/{productoId}", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Listar reportes guardados por producto con HATEOAS")
    public CollectionModel<EntityModel<ReporteStockResponseDTO>> listarReportesPorProducto(@PathVariable Long productoId) {
        List<EntityModel<ReporteStockResponseDTO>> reportes = reporteStockService.listarReportesPorProducto(productoId).stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(reportes,
                linkTo(methodOn(ReporteStockControllerV2.class).listarReportesPorProducto(productoId)).withSelfRel(),
                linkTo(methodOn(ReporteStockControllerV2.class).listarReportesGuardados()).withRel("reportes-guardados"),
                Link.of(productoPublicUrl + "/" + productoId).withRel("producto"));
    }

    private EntityModel<ReporteStockGeneralDTO> agregarLinksReporteGeneral(ReporteStockGeneralDTO item) {
        EntityModel<ReporteStockGeneralDTO> model = EntityModel.of(item,
                linkTo(methodOn(ReporteStockControllerV2.class).generarReporteGeneralStock()).withRel("stock-general"),
                Link.of(inventarioPublicUrl).withRel("inventario"));

        if (item.getProductoId() != null) {
            model.add(Link.of(productoPublicUrl + "/" + item.getProductoId()).withRel("producto"));
            model.add(linkTo(methodOn(ReporteStockControllerV2.class).listarReportesPorProducto(item.getProductoId())).withRel("reportes-por-producto"));
        }

        return model;
    }
    private EntityModel<InventarioDTO> agregarLinksInventario(InventarioDTO item) {
        EntityModel<InventarioDTO> model = EntityModel.of(item,
                linkTo(methodOn(ReporteStockControllerV2.class).listarInventarioDesdeInventario()).withRel("inventario"),
                Link.of(inventarioPublicUrl).withRel("inventario-service"));

        if (item.getProductoId() != null) {
            model.add(Link.of(productoPublicUrl + "/" + item.getProductoId()).withRel("producto"));
            model.add(linkTo(methodOn(ReporteStockControllerV2.class).listarReportesPorProducto(item.getProductoId())).withRel("reportes-por-producto"));
        }

        return model;
    }

}
