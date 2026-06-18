package cl.reporte_stock_service.ReporteStock.client;

import cl.reporte_stock_service.ReporteStock.dto.ProductoDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class ProductoClient {

    private final WebClient webClient;

    public ProductoClient(@Value("${producto.service.url}") String productoServiceUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(productoServiceUrl)
                .build();
    }

    public ProductoDTO obtenerProductoPorId(Long productoId) {
        try {
            System.out.println("[REPORTE-STOCK] Consultando producto-service. Producto ID: " + productoId);
            return webClient.get()
                    .uri("/{id}", productoId)
                    .retrieve()
                    .bodyToMono(ProductoDTO.class)
                    .block();
        } catch (WebClientResponseException.NotFound ex) {
            throw new RuntimeException("Producto no encontrado con ID: " + productoId);
        } catch (WebClientResponseException ex) {
            System.err.println("[REPORTE-STOCK ERROR] Producto respondió con error: " + ex.getStatusCode());
            throw new RuntimeException("No se pudo obtener el producto con ID: " + productoId);
        } catch (Exception ex) {
            System.err.println("[REPORTE-STOCK ERROR] No se pudo conectar con producto-service: " + ex.getMessage());
            throw new RuntimeException("No se pudo conectar con el microservicio de producto");
        }
    }
}
