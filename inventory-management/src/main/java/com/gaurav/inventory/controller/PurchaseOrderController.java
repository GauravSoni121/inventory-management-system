package com.gaurav.inventory.controller;

import com.gaurav.inventory.dto.PurchaseOrderRequest;
import com.gaurav.inventory.entity.PurchaseOrder;
import com.gaurav.inventory.service.PurchaseOrderService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    public PurchaseOrderController(
            PurchaseOrderService purchaseOrderService) {
        this.purchaseOrderService = purchaseOrderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseOrder createOrder(
            @Valid @RequestBody PurchaseOrderRequest request) {
        return purchaseOrderService.createOrder(request);
    }

    @GetMapping
    public List<PurchaseOrder> getAllOrders() {
        return purchaseOrderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public PurchaseOrder getOrder(@PathVariable Long id) {
        return purchaseOrderService.getOrder(id);
    }

    @PostMapping("/{id}/receive")
    public PurchaseOrder receiveOrder(
            @PathVariable Long id,
            @RequestParam String warehouseCode) {

        return purchaseOrderService.receiveOrder(id, warehouseCode);
    }
}