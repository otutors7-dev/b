package com.jobportal.custom.aspects;

import java.time.LocalDateTime;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect //declares an advisor class(advice + pointcuts)
@Component //declares a generic spring bean
public class LoggingAspect {
	
	/*
	 * Intercept & log , ANY request coming to this backend application
	 * - before it reaches the Rest Controller
	 */
	@Before("execution (* com.jobportal.controller.*.*(..))")
	public void logEveryRequest(JoinPoint joinPoint) {
		System.out.println("##### Intercepting method "+joinPoint+" TS - "+LocalDateTime.now());
	}

}
