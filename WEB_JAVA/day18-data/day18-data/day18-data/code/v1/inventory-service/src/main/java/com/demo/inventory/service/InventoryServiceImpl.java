package com.demo.inventory.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.inventory.custom_exceptions.ResourceNotFoundException;
import com.demo.inventory.dto.ApiResponse;
import com.demo.inventory.dto.InventoryResponse;
import com.demo.inventory.dto.StockRequest;
import com.demo.inventory.entity.InventoryItem;
import com.demo.inventory.repository.InventoryRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl {

	private final InventoryRepository inventoryRepository;
	

	/**
	 * Check if a single SKU is in stock 
	 * with at least the requested quantity.
	 * 
	 */
	public InventoryResponse checkStock(String skuCode, int requestedQty) {
		log.info("Checking stock for SKU: {} | Requested: {}", skuCode, requestedQty);	
		return map(skuCode,requestedQty);
	}

	

	/**
	 * Reduce stock when an order is confirmed. 
	 * In a real world system this would be in a
	 * distributed transaction / saga.
	 */
	@Transactional
	public ApiResponse deductStock(StockRequest request) {
		String skuCode=request.skuCode();
		int qty=request.quantity();
		InventoryItem item = inventoryRepository.findBySkuCode(skuCode)
				.orElseThrow(() -> new ResourceNotFoundException("SKU not found: " + skuCode));

		if (item.getQuantity() < qty) {
			throw new RuntimeException("Insufficient stock for SKU: " + skuCode);
		}

		item.setQuantity(item.getQuantity() - qty);		
		log.info("Deducted {} units from SKU {}. Remaining: {}", qty, skuCode, item.getQuantity());
		return new ApiResponse("Deducted stock - SkuCode"+skuCode, "Success");
	}

	private InventoryResponse map(String skuCode, int requestedQty) {
	    InventoryItem inventoryItem = inventoryRepository.findBySkuCode(skuCode)
	            .orElseThrow(() -> new ResourceNotFoundException("SKU not found: " + skuCode));

	    boolean isInStock = inventoryItem.getQuantity() >= requestedQty;

	    return new InventoryResponse(
	            inventoryItem.getSkuCode(),
	            inventoryItem.getProductName(),
	            isInStock,
	            inventoryItem.getQuantity(),
	            inventoryItem.getPrice()
	    );
	}

}
