package com.goodstrade.cataloginventory.interfaces.internal;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.cataloginventory.application.command.AdjustInventoryCommand;
import com.goodstrade.cataloginventory.application.dto.InventoryDto;
import com.goodstrade.cataloginventory.application.dto.ProductDto;
import com.goodstrade.cataloginventory.application.service.CatalogInventoryApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/merchants/{merchantId}")
@RequiredArgsConstructor
public class InternalCatalogInventoryController {

    private final CatalogInventoryApplicationService applicationService;

    @GetMapping("/products/{sku}")
    public ApiResponse<ProductDto> getProduct(@PathVariable Long merchantId, @PathVariable String sku) {
        return ApiResponse.success(applicationService.getProduct(merchantId, sku));
    }

    @PostMapping("/inventory/decrease")
    public ApiResponse<InventoryDto> decrease(@PathVariable Long merchantId,
                                              @Valid @RequestBody AdjustInventoryCommand command) {
        return ApiResponse.success(applicationService.decreaseInventory(merchantId, command));
    }

    @PostMapping("/inventory/increase")
    public ApiResponse<InventoryDto> increase(@PathVariable Long merchantId,
                                              @Valid @RequestBody AdjustInventoryCommand command) {
        return ApiResponse.success(applicationService.increaseInventory(merchantId, command));
    }
}
