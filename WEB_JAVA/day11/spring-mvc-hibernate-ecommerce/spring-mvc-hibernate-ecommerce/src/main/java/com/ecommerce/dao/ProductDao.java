package com.ecommerce.dao;

import java.util.List;

import com.ecommerce.entities.Product;

public interface ProductDao {
//get all products
	List<Product> getAllProducts();
}
