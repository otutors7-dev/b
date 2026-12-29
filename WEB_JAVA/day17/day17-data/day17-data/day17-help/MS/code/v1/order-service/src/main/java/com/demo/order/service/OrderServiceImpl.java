package com.demo.order.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.order.dto.OrderRequest;
import com.demo.order.dto.OrderResponse;
import com.demo.order.entity.Order;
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
	
	
	

	public OrderResponse placeOrder(OrderRequest request) {
		// generate random UUID (Universally unique identifier) - 36 characters
		String orderNum = "ORD-" + UUID.randomUUID().toString();
			
		String skuCode = request.skuCode();
		int quantity = request.quantity();
		log.info("Processing order {} for SKU: {}", orderNum, skuCode);

		
		
		/*
		 * 1. MS call to Inventory Service to check the stock
		 * 2. If inventory item is in stock , then create Order
		 * 3. Set customer name , order number , quantity , product sku code
		 * 4. From Inventory response 
		 *  - set product name
		 *  - compute & set total price
		 *  5. Set order status - Confirmed
		 *  6. Make another call to  Inventory MS
		 *   -> to deduct the stock
		 *  7. Save the order in DB
		 *  8. Map Order entity -> DTO & send it to controller.
		 */
		
		
		return null;

	}

	public List<OrderResponse> getAllOrders() {
		return orderRepository.findAll()
				.stream()
				.map(order -> jsonMapper.convertValue(order, OrderResponse.class))
				.toList();
	}

	public OrderResponse getOrderById(Long id) {

		Order order = orderRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Order not found: " + id));
		return jsonMapper.convertValue(order, OrderResponse.class);
	}
}
