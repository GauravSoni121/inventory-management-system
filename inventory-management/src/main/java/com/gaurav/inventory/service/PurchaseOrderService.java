package com.gaurav.inventory.service;

import com.gaurav.inventory.dto.OrderItemRequest;
import com.gaurav.inventory.dto.PurchaseOrderRequest;
import com.gaurav.inventory.dto.StockRequest;
import com.gaurav.inventory.entity.Product;
import com.gaurav.inventory.entity.PurchaseOrder;
import com.gaurav.inventory.entity.PurchaseOrderItem;
import com.gaurav.inventory.repository.ProductRepository;
import com.gaurav.inventory.repository.PurchaseOrderRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Locale;

@Service
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;

    public PurchaseOrderService(
            PurchaseOrderRepository purchaseOrderRepository,
            ProductRepository productRepository,
            InventoryService inventoryService) {

        this.purchaseOrderRepository = purchaseOrderRepository;
        this.productRepository = productRepository;
        this.inventoryService = inventoryService;
    }

    @Transactional
    public PurchaseOrder createOrder(PurchaseOrderRequest request) {

        PurchaseOrder order = new PurchaseOrder();
        order.setSupplierName(request.supplierName().trim());
        order.setStatus("PENDING");

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.items()) {

            Product product = productRepository
                    .findById(itemRequest.productId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Product not found: " + itemRequest.productId()));

            PurchaseOrderItem item = new PurchaseOrderItem();
            item.setPurchaseOrder(order);
            item.setProduct(product);
            item.setQuantity(itemRequest.quantity());
            item.setUnitPrice(product.getPrice());

            order.getItems().add(item);

            BigDecimal itemTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.quantity()));

            total = total.add(itemTotal);
        }

        order.setTotalAmount(total);

        return purchaseOrderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public java.util.List<PurchaseOrder> getAllOrders() {
        java.util.List<PurchaseOrder> orders = purchaseOrderRepository.findAll();
        orders.forEach(order -> order.getItems().size());
        return orders;
    }

    @Transactional(readOnly = true)
    public PurchaseOrder getOrder(Long id) {
        PurchaseOrder order = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Purchase order not found"));

        order.getItems().size();

        return order;
    }

    @Transactional
    public PurchaseOrder receiveOrder(Long id, String warehouseCode) {

        PurchaseOrder order = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Purchase order not found"));

        if (!"PENDING".equals(order.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending purchase orders can be received");
        }

        String warehouse = warehouseCode.trim()
                .toUpperCase(Locale.ROOT);

        for (PurchaseOrderItem item : order.getItems()) {

            StockRequest stockRequest = new StockRequest(
                    item.getProduct().getId(),
                    warehouse,
                    item.getQuantity()
            );

            inventoryService.receiveStock(stockRequest);
        }

        order.setStatus("COMPLETED");

        return purchaseOrderRepository.save(order);
    }
}