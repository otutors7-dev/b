package com.demo.order.inventory.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.demo.order.dto.ApiResponse;
import com.demo.order.dto.InventoryResponse;
import com.demo.order.dto.StockRequest;

@FeignClient(name="inventory-service"
,path="/inventory"
		)
public interface InventoryClient {
	/*
	 * REST API call to check stock
	 */
	@GetMapping("/check/{skuCode}/{quantity}")
    public InventoryResponse checkStock(
            @PathVariable String skuCode,
            @PathVariable int quantity);
	
	/*
	 * REST API call to deduct stock
	 */
	 @PutMapping("/deduct")
	    public ApiResponse deductStock(
	            @RequestBody StockRequest request);

}
