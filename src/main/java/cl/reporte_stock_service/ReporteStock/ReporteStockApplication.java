package cl.reporte_stock_service.ReporteStock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication
public class ReporteStockApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReporteStockApplication.class, args);
    }
}
