package com.ecommerce.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/*
 * product id : Long (auto increment) - PK

name : string (unique) : varchar(50) - not null

product description : string : varchar(300) - not null

manufacture date : LocalDate - not null

price : Double - not null

available quantity : Integer - not null

category : enum (STATIONARY,SHOES,GRAINS,OIL...) - not null

creation date : date - auto generated

last updated - datetime - auto generated
 */
//lombok
@NoArgsConstructor
@Getter
@Setter
@ToString
//JPA
@Entity
@Table(name="produts")
public class Product {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="product_id")
	private Long productId;
	@CreationTimestamp
	@Column(name="creation_date")
	private LocalDate creationDate;
	@UpdateTimestamp
	@Column(name="last_updated")
	private LocalDateTime lastUpdated;
	@Column(unique = true,length = 50,nullable = false)
	private String name;
	@Column(nullable = false)
	private String description;
	@Column(name="manufacture_date",nullable = false)
	private LocalDate manufactureDate;
	@Column(nullable = false)
	private Double price;
	@Column(name="available_quantity",nullable = false)
	private Integer availableQuantity;
	@Enumerated(EnumType.STRING)
	private Category category;
	

}
