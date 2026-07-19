package com.aladly.inventory.service;


import com.aladly.inventory.model.Inventory;
import com.aladly.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepository;

    public boolean isInStock(String skuCode,Integer quantity) {
        log.info("In stock service skuCode {} quantity {}", skuCode, quantity);
        boolean inStock =  inventoryRepository.existsBySkuCodeAndQuantityGreaterThanEqual(skuCode,quantity);
        log.info("In stock service skuCode {} quantity {}, is inStock {}", skuCode, quantity, inStock);
        return inStock;
    }
}
