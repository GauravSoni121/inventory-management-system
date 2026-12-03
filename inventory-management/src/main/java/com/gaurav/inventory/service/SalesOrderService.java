package com.gaurav.inventory.service;

import com.gaurav.inventory.dto.OrderItemRequest;
import com.gaurav.inventory.dto.SalesOrderRequest;
import com.gaurav.inventory.dto.StockRequest;
import com.gaurav.inventory.entity.Product;
import com.gaurav.inventory.entity.SalesOrder;
import com.gaurav.inventory.entity.SalesOrderItem;
import com.gaurav.inventory.repository.ProductRepository;
import com.gaurav.inventory.repository.SalesOrderRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
public class SalesOrderService {

    private final SalesOrderRepository salesOrderRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;

    public SalesOrderService(
            SalesOrderRepository salesOrderRepository,
            ProductRepository productRepository,
            InventoryService inventoryService) {

        this.salesOrderRepository = salesOrderRepository;
        this.productRepository = productRepository;
        this.inventoryService = inventoryService;
    }

    @Transactional
    public SalesOrder createOrder(SalesOrderRequest request) {

        SalesOrder order = new SalesOrder();
        order.setCustomerName(request.customerName().trim());
        order.setStatus("PENDING");

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.items()) {

            Product product = productRepository
                    .findById(itemRequest.productId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Product not found: " + itemRequest.productId()));

            SalesOrderItem item = new SalesOrderItem();
            item.setSalesOrder(order);
            item.setProduct(product);
            item.setQuantity(itemRequest.quantity());
            item.setUnitPrice(product.getPrice());

            order.getItems().add(item);

            BigDecimal itemTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.quantity()));

            total = total.add(itemTotal);
        }

        order.setTotalAmount(total);

        return salesOrderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<SalesOrder> getAllOrders() {

        List<SalesOrder> orders = salesOrderRepository.findAll();

        orders.forEach(order -> order.getItems().size());

        return orders;
    }

    @Transactional(readOnly = true)
    public SalesOrder getOrder(Long id) {

        SalesOrder order = salesOrderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Sales order not found"));

        order.getItems().size();

        return order;
    }

    @Transactional
    public SalesOrder fulfillOrder(Long id, String warehouseCode) {
        SalesOrder order = salesOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Sales order not found"));

        if (!"PENDING".equals(order.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending sales orders can be fulfilled");
        }

        String warehouse = warehouseCode.trim()
                .toUpperCase(Locale.ROOT);

        for (SalesOrderItem item : order.getItems()) {

            StockRequest stockRequest = new StockRequest(
                    item.getProduct().getId(),
                    warehouse,
                    item.getQuantity()
            );

            inventoryService.issueStock(stockRequest);
        }

        order.setStatus("COMPLETED");

        return salesOrderRepository.save(order);
    }
}