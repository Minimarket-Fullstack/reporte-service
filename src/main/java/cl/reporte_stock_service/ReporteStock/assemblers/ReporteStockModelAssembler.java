package cl.reporte_stock_service.ReporteStock.assemblers;

import cl.reporte_stock_service.ReporteStock.controller.ReporteStockControllerV2;
import cl.reporte_stock_service.ReporteStock.dto.ReporteStockResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class ReporteStockModelAssembler implements RepresentationModelAssembler<ReporteStockResponseDTO, EntityModel<ReporteStockResponseDTO>> {

    @Value("${producto.service.url}")
    private String productoServiceUrl;

    @Value("${producto.public.url:${producto.service.url}}")
    private String productoPublicUrl;

    @Override
    public EntityModel<ReporteStockResponseDTO> toModel(ReporteStockResponseDTO reporte) {
        EntityModel<ReporteStockResponseDTO> model = EntityModel.of(reporte,
                linkTo(methodOn(ReporteStockControllerV2.class).buscarReporteGuardadoPorId(reporte.getId())).withSelfRel(),
                linkTo(methodOn(ReporteStockControllerV2.class).listarReportesGuardados()).withRel("reportes-guardados"),
                linkTo(methodOn(ReporteStockControllerV2.class).listarReportesPorProducto(reporte.getProductoId())).withRel("reportes-por-producto"));

        if (reporte.getProductoId() != null) {
            model.add(Link.of(productoPublicUrl + "/" + reporte.getProductoId()).withRel("producto"));
        }

        return model;
    }
}
