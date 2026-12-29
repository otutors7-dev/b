package com.demo.inventory.service;

import com.demo.inventory.dto.InventoryResponse;
import com.demo.inventory.dto.StockRequest;

public interface InventoryService {
	InventoryResponse checkStock(String skuCode, int requestedQty);

	void deductStock(StockRequest request);

}
