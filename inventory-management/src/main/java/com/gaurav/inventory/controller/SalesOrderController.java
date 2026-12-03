package com.gaurav.inventory.controller;

import com.gaurav.inventory.dto.SalesOrderRequest;
import com.gaurav.inventory.entity.SalesOrder;
import com.gaurav.inventory.service.SalesOrderService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales-orders")
public class SalesOrderController {

    private final SalesOrderService salesOrderService;

    public SalesOrderController(SalesOrderService salesOrderService) {
        this.salesOrderService = salesOrderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SalesOrder createOrder(
            @Valid @RequestBody SalesOrderRequest request) {
        return salesOrderService.createOrder(request);
    }

    @GetMapping
    public List<SalesOrder> getAllOrders() {
        return salesOrderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public SalesOrder getOrder(@PathVariable Long id) {
        return salesOrderService.getOrder(id);
    }

    @PostMapping("/{id}/fulfill")
    public SalesOrder fulfillOrder(
            @PathVariable Long id,
            @RequestParam String warehouseCode) {

        return salesOrderService.fulfillOrder(id, warehouseCode);
    }
}