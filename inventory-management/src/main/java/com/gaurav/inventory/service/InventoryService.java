
package com.gaurav.inventory.service;

import com.gaurav.inventory.dto.StockRequest;
import com.gaurav.inventory.entity.Inventory;
import com.gaurav.inventory.entity.Product;
import com.gaurav.inventory.entity.StockMovement;
import com.gaurav.inventory.repository.InventoryRepository;
import com.gaurav.inventory.repository.ProductRepository;

import com.gaurav.inventory.repository.StockMovementRepository;
import com.gaurav.inventory.repository.StockRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

import com.gaurav.inventory.dto.TransferRequest;
import java.util.Objects;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    public InventoryService(
            InventoryRepository inventoryRepository,
            ProductRepository productRepository, StockMovementRepository stockMovementRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Transactional
    public Inventory receiveStock(StockRequest request) {
        Product product = productRepository.findById(
                        request.productId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        String warehouse = request.warehouseCode()
                .trim().toUpperCase(Locale.ROOT);

        Inventory inventory = inventoryRepository
                .findByProductIdAndWarehouseCode(
                        product.getId(), warehouse)
                .orElseGet(() -> {
                    Inventory newInventory = new Inventory();
                    newInventory.setProduct(product);
                    newInventory.setWarehouseCode(warehouse);
                    newInventory.setQuantity(0);
                    return newInventory;
                });

        inventory.setQuantity(
                inventory.getQuantity() + request.quantity());


        Inventory saved = inventoryRepository.save(inventory);

        StockMovement movement = new StockMovement();
        movement.setInventory(saved);
        movement.setMovementType("STOCK_IN");
        movement.setQuantity(request.quantity());
        movement.setQuantityAfter(saved.getQuantity());
        movement.setReason("Stock received");

        stockMovementRepository.save(movement);

        return saved;

    }

    @Transactional(readOnly = true)
    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Inventory> getByWarehouse(String warehouseCode) {
        return inventoryRepository.findByWarehouseCode(
                warehouseCode.trim().toUpperCase(Locale.ROOT));
    }

    @Transactional(readOnly = true)
    public List<StockMovement> getMovementHistory(Long inventoryId) {
        return stockMovementRepository
                .findByInventoryIdOrderByCreatedAtDesc(inventoryId);
    }

    @Transactional
    public Inventory issueStock(StockRequest request) {
        String warehouse = request.warehouseCode()
                .trim().toUpperCase(Locale.ROOT);

        Inventory inventory = inventoryRepository.findforUdate(
                request.productId(), warehouse)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Inventory record not found"));
        int available = inventory.getQuantity();
        int requested = request.quantity();

        if(requested > available){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Insufficicent stock. Available:" + available);
        }

        int remaining = available - requested;
        inventory.setQuantity(remaining);

        Inventory saved = inventoryRepository.save(inventory);

        StockMovement movement = new StockMovement();
        movement.setInventory(saved);
        movement.setMovementType("STOCK_OUT");
        movement.setQuantity(requested);
        movement.setQuantityAfter(remaining);
        movement.setReason("Stock issued");


        stockMovementRepository.save(movement);

        return saved;

    }

    @Transactional(readOnly = true)
    public List<Inventory> getLowStock() {
        return inventoryRepository.findAll().stream()
                .filter(i -> i.getQuantity()
                        <= i.getProduct().getLowStockThreshold())
                .toList();
    }


    @Transactional
    public void transferStock(TransferRequest request) {

        String source = request.sourceWarehouse()
                .trim().toUpperCase(Locale.ROOT);

        String destination = request.destinationWarehouse()
                .trim().toUpperCase(Locale.ROOT);

        if (source.equals(destination)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Source and destination must be different");
        }

        // Lock both records in a consistent order to reduce deadlocks.
        String firstWarehouse = source.compareTo(destination) < 0
                ? source : destination;

        String secondWarehouse = source.compareTo(destination) < 0
                ? destination : source;

        Inventory first = inventoryRepository.findforUdate(
                        request.productId(), firstWarehouse)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inventory not found: " + firstWarehouse));

        Inventory second = inventoryRepository.findforUdate(
                        request.productId(), secondWarehouse)
                .orElseGet(() -> {
                    Product product = productRepository
                            .findById(request.productId())
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.NOT_FOUND, "Product not found"));

                    Inventory inventory = new Inventory();
                    inventory.setProduct(product);
                    inventory.setWarehouseCode(secondWarehouse);
                    inventory.setQuantity(0);
                    return inventoryRepository.saveAndFlush(inventory);
                });

        Inventory sourceInventory =
                source.equals(firstWarehouse) ? first : second;

        Inventory destinationInventory =
                destination.equals(firstWarehouse) ? first : second;

        int available = sourceInventory.getQuantity();
        int requested = request.quantity();

        if (requested > available) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient stock. Available: " + available);
        }

        int sourceRemaining = available - requested;
        int destinationRemaining = Math.addExact(
                destinationInventory.getQuantity(), requested);

        sourceInventory.setQuantity(sourceRemaining);
        destinationInventory.setQuantity(destinationRemaining);

        inventoryRepository.save(sourceInventory);
        inventoryRepository.save(destinationInventory);

        StockMovement outgoing = new StockMovement();
        outgoing.setInventory(sourceInventory);
        outgoing.setMovementType("TRANSFER_OUT");
        outgoing.setQuantity(requested);
        outgoing.setQuantityAfter(sourceRemaining);
        outgoing.setReason("Transfer to " + destination);

        StockMovement incoming = new StockMovement();
        incoming.setInventory(destinationInventory);
        incoming.setMovementType("TRANSFER_IN");
        incoming.setQuantity(requested);
        incoming.setQuantityAfter(destinationRemaining);
        incoming.setReason("Transfer from " + source);

        stockMovementRepository.save(outgoing);
        stockMovementRepository.save(incoming);
    }
}
