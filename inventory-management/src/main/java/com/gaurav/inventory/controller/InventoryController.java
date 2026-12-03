
package com.gaurav.inventory.controller;

import com.gaurav.inventory.dto.StockRequest;
import com.gaurav.inventory.dto.TransferRequest;
import com.gaurav.inventory.entity.Inventory;
import com.gaurav.inventory.entity.StockMovement;
import com.gaurav.inventory.service.InventoryService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/receive")
    public Inventory receiveStock(
            @Valid @RequestBody StockRequest request) {
        return inventoryService.receiveStock(request);
    }

    @GetMapping
    public List<Inventory> getAllInventory() {
        return inventoryService.getAllInventory();
    }

    @GetMapping("/warehouse/{code}")
    public List<Inventory> getByWarehouse(
            @PathVariable String code) {
        return inventoryService.getByWarehouse(code);
    }

    @GetMapping("/{inventoryId}/movements")
    public List<StockMovement> getMovements(
            @PathVariable Long inventoryId) {
        return inventoryService.getMovementHistory(inventoryId);
    }

    @PostMapping("/issue")
        public Inventory issueStock(
                @Valid @RequestBody StockRequest request) {
        return inventoryService.issueStock(request);
    }

    @GetMapping("/low-stock")
    public List<Inventory> getLowStock() {
        return inventoryService.getLowStock();
    }

    @PostMapping("/transfer")
    @ResponseStatus(HttpStatus.OK)
    public void transferStock(
            @Valid @RequestBody TransferRequest request) {
        inventoryService.transferStock(request);
    }
}
