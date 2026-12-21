package com.ecommerce.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ecommerce.service.ProductService;

@Controller
@RequestMapping("/products")
public class ProductController {
	//depcy
	@Autowired
	private ProductService productService;
	public ProductController() {
		System.out.println("in ctor of "+getClass());
	}
	/*
	 * URI  /products/list
	 * GET
	 * Render product list page (model map)
	 */
	@GetMapping("/list")
	public String renderProductList(Model map) {
		System.out.println("in render product list");
		map.addAttribute("product_list", productService.getAllProducts());
		return "product/list";//AVN - /WEB-INF/views/product/list.jsp
	}
	
	

}
