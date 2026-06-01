package com.goodstrade.cataloginventory.interfaces.rest;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.cataloginventory.application.command.CreateProductCommand;
import com.goodstrade.cataloginventory.application.command.RestockCommand;
import com.goodstrade.cataloginventory.application.dto.InventoryDto;
import com.goodstrade.cataloginventory.application.dto.ProductDto;
import com.goodstrade.cataloginventory.application.service.CatalogInventoryApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/merchants/{merchantId}")
@RequiredArgsConstructor
public class CatalogInventoryController {

    private final CatalogInventoryApplicationService applicationService;

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProductDto> createProduct(@PathVariable Long merchantId,
                                                   @Valid @RequestBody CreateProductCommand command) {
        return ApiResponse.success(applicationService.createProduct(merchantId, command));
    }

    @GetMapping("/products")
    public ApiResponse<List<ProductDto>> listProducts(@PathVariable Long merchantId) {
        return ApiResponse.success(applicationService.listProducts(merchantId));
    }

    @GetMapping("/products/{sku}")
    public ApiResponse<ProductDto> getProduct(@PathVariable Long merchantId, @PathVariable String sku) {
        return ApiResponse.success(applicationService.getProduct(merchantId, sku));
    }

    @PostMapping("/inventory/restock")
    public ApiResponse<InventoryDto> restock(@PathVariable Long merchantId,
                                             @Valid @RequestBody RestockCommand command) {
        return ApiResponse.success(applicationService.restock(merchantId, command));
    }

    @GetMapping("/inventory")
    public ApiResponse<List<InventoryDto>> listInventory(@PathVariable Long merchantId) {
        return ApiResponse.success(applicationService.listInventory(merchantId));
    }
}
