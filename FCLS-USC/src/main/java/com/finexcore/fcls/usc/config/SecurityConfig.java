//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : SecurityConfig.java                         //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 26Jan2024            						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : BCrypt Password loading the bean            //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class SecurityConfig {

	@Bean
	public BCryptPasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}