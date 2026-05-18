package cl.reporte_stock_service.ReporteStock.client;

import cl.reporte_stock_service.ReporteStock.dto.InventarioDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

@Component
public class InventarioClient {

    private final WebClient webClient;

    public InventarioClient(@Value("${inventario.service.url}") String inventarioServiceUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(inventarioServiceUrl)
                .build();
    }

    public List<InventarioDTO> obtenerInventarioCompleto() {
        try {
            System.out.println("[REPORTE-STOCK] Consultando inventario-service para generar reporte.");
            return webClient.get()
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<InventarioDTO>>() {})
                    .block();
        } catch (WebClientResponseException ex) {
            System.err.println("[REPORTE-STOCK ERROR] Inventario respondió con error: " + ex.getStatusCode());
            throw new RuntimeException("No se pudo obtener el inventario. Revise que inventario-service esté funcionando.");
        } catch (Exception ex) {
            System.err.println("[REPORTE-STOCK ERROR] No se pudo conectar con inventario-service: " + ex.getMessage());
            throw new RuntimeException("No se pudo conectar con el microservicio de inventario");
        }
    }
}
