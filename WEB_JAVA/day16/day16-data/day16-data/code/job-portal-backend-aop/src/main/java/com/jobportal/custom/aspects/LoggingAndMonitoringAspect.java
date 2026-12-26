package com.jobportal.custom.aspects;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Aspect // declares an advisor class(advice + pointcuts)
@Component // declares a generic spring bean
@Slf4j
public class LoggingAndMonitoringAspect {
	/*
	 * In case of reusable point cut expressions - don't inline the pointcut
	 * expression along with the advice - Instead use annotation
	 */
	@Pointcut("execution (* com.jobportal.controller.*.*(..))")
	void interceptAllRequests() {
	}

	/*
	 * Intercept & log , ANY request coming to this backend application - before it
	 * reaches the Rest Controller
	 */
//	@Before("execution (* com.jobportal.controller.*.*(..))")
	@Before("interceptAllRequests()")
	public void logEveryRequest(JoinPoint joinPoint) {
		log.info("#####Before Advice : Intercepting method {} At Time  {} with the arg {} ", joinPoint, LocalDateTime.now(),
				Arrays.toString(joinPoint.getArgs()));
	}

	/*
	 * Objective - performance measurement - Find out how much time required for
	 * process of any request coming to this backend app
	 * 
	 */
	@Around("interceptAllRequests()")
	public Object measurePerformance(ProceedingJoinPoint joinPoint) throws Throwable {
		log.info("###Intercepting Before in Around advice");
		LocalDateTime start = LocalDateTime.now();
		// allow the control to continue to method exec
		
		try {
			 return joinPoint.proceed();
		} finally {
			log.info("##### Intercepting After in Around advice");
			long msec = Duration.between(start, LocalDateTime.now()).toMillis();
			log.info("##### Request - {} Time Taken {}", joinPoint, msec);

		}
		

	}

}
