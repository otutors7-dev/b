package com.ecommerce.dao;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.ecommerce.entities.Product;

@Repository
public class ProductDaoImpl implements ProductDao {
	@Autowired
	private SessionFactory factory;

	@Override
	public List<Product> getAllProducts() {
		String jpql="select p from Product p";
		return factory.getCurrentSession()
				.createQuery(jpql, Product.class)
				.getResultList();
	}

}
