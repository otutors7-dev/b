package com.demo.inventory.dto;

import java.time.LocalDateTime;

//ApiResp DTO(status : failure , timestamp , message)
public record ApiResponse(String status, LocalDateTime timeStamp, String message) {
//overloaded constructor in the record
	public ApiResponse(String status, String message) {
		this(status, LocalDateTime.now(), message);

	}
}
