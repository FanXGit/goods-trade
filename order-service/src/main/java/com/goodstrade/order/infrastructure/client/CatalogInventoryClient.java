package com.goodstrade.order.infrastructure.client;

import com.goodstrade.common.api.ApiResponse;
import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@FeignClient(name = "catalog-inventory-service", url = "${clients.catalog-inventory.url}")
public interface CatalogInventoryClient {

    @GetMapping("/internal/merchants/{merchantId}/products/{sku}")
    ApiResponse<ProductResponse> getProduct(@PathVariable("merchantId") Long merchantId,
                                            @PathVariable("sku") String sku);

    @PostMapping("/internal/merchants/{merchantId}/inventory/decrease")
    ApiResponse<InventoryResponse> decrease(@PathVariable("merchantId") Long merchantId,
                                            @RequestBody AdjustRequest request);

    @PostMapping("/internal/merchants/{merchantId}/inventory/increase")
    ApiResponse<InventoryResponse> increase(@PathVariable("merchantId") Long merchantId,
                                            @RequestBody AdjustRequest request);

    @Data
    class ProductResponse {
        private String sku;
        private String name;
        private BigDecimal price;
        private int quantity;
    }

    @Data
    class AdjustRequest {
        private String sku;
        private int quantity;
    }

    @Data
    class InventoryResponse {
        private String sku;
        private int quantity;
    }
}
