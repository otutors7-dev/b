package com.demo.order.service;

import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.demo.order.custom_exceptions.InsufficientStockException;
import com.demo.order.dto.ApiResponse;
import com.demo.order.dto.InventoryResponse;
import com.demo.order.dto.OrderRequest;
import com.demo.order.dto.OrderResponse;
import com.demo.order.dto.StockRequest;
import com.demo.order.entity.Order;
import com.demo.order.entity.OrderStatus;
import com.demo.order.inventory.client.InventoryClient;
import com.demo.order.repository.OrderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderServiceImpl implements OrderService {
	private final OrderRepository orderRepository;
	private final JsonMapper jsonMapper;
	private final InventoryClient inventoryFeignClient;
	

	public OrderResponse placeOrder(OrderRequest request) {
		// generate random UUID (Universally unique identifier) - 36 characters
		String orderNum = "ORD-" + UUID.randomUUID().toString();

		String skuCode = request.skuCode();
		int quantity = request.quantity();
		String customerName = request.customerName();
		log.info("Processing order {} for SKU: {}", orderNum, skuCode);

		/*
		 * 1. MS call to Inventory Service to check the stock 2. If inventory item is in
		 * stock , then create Order 3. Set customer name , order number , quantity ,
		 * product sku code 4. From Inventory response - set product name - compute &
		 * set total price 5. Set order status - Confirmed 6. Make another call to
		 * Inventory MS -> to deduct the stock 7. Save the order in DB 8. Map Order
		 * entity -> DTO & send it to controller.
		 */

		log.info("REST Call using OpenFeign - to check stock");
		InventoryResponse inventoryResponse = inventoryFeignClient.checkStock(skuCode, quantity);
		log.info("inventory service returned  {}", inventoryResponse);
		if (!inventoryResponse.inStock())
			throw new InsufficientStockException("Stock Insufficient!!!");
		/*
		 * String orderNumber, String skuCode, String productName, String customerName,
		 * int quantity, double totalPrice
		 */
		Order order = new Order(orderNum, skuCode, inventoryResponse.productName(), customerName, quantity,
				inventoryResponse.price() * quantity);
		/*
		 * Make another sync - REST API call - PaymentService - assuming success here
		 */
		/*
		 * Make another sync - REST API call - to Inventory Service - to reduce stock
		 */
		ApiResponse apiResponse = inventoryFeignClient.deductStock(new StockRequest(skuCode, quantity));
		log.info("Inter MS call Feign Client {} ",apiResponse);
		order.setStatus(OrderStatus.CONFIRMED);
		
		
		Order persistentOrder = orderRepository.save(order);
		return jsonMapper.convertValue(persistentOrder, OrderResponse.class);

	}

	public List<OrderResponse> getAllOrders() {
		return orderRepository.findAll().stream().map(order -> jsonMapper.convertValue(order, OrderResponse.class))
				.toList();
	}

	public OrderResponse getOrderById(Long id) {

		Order order = orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order not found: " + id));
		return jsonMapper.convertValue(order, OrderResponse.class);
	}
}
