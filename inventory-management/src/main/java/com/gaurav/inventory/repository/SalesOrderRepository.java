package com.gaurav.inventory.repository;

import com.gaurav.inventory.entity.SalesOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesOrderRepository
        extends JpaRepository<SalesOrder, Long> {
}