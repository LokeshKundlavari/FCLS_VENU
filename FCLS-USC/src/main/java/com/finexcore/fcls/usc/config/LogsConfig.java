//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : LogsConfig                   				  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                          	  //
//		Written on                      : 18Dec2023                                   //
//      Code Review by                  : Charm Bautista                 		      //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Logging using Aspects           			  //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@Slf4j
public class LogsConfig {

	@Before("execution(* com.finexcore.fcls.usc.web.*Controller.*(..))")
	public void before(JoinPoint joinPoint) {
		String methodName = joinPoint.getSignature().getName();
		String className = joinPoint.getTarget().getClass().getSimpleName();
		log.info("Entered into {}() method from {}", methodName, className);
		//Object[] args = joinPoint.getArgs();
		//log.info("Arguments Passed: {}", args);
	}

	@After("execution(* com.finexcore.fcls.usc.web.*Controller.*(..))")
	public void after(JoinPoint joinPoint) {
		String methodName = joinPoint.getSignature().getName();
		String className = joinPoint.getTarget().getClass().getSimpleName();
		log.info("Exit from {}() method from {}", methodName, className);
	}

	@AfterThrowing(value = "execution(* com.finexcore.fcls.usc.web.*Controller.*(..))", throwing = "ex")
	public void logAfterThrowing(JoinPoint joinPoint, Exception ex) {
		String className = joinPoint.getTarget().getClass().getSimpleName();
		String methodName = joinPoint.getSignature().getName();
		log.error("Exception in {}() method from {} - Message: {}", methodName, className, ex.getMessage());
	}
}
