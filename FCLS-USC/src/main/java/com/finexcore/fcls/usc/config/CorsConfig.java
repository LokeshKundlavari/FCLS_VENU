//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : SwaggerConfig                               //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 27May2024                                   //
//      Code Review by                  : N/A                                		  //
//      Code Review on                  : N/A                                         //
//		Description                     : This class to handle the multiple session.  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

	@Bean
	public CorsFilter corsFilter() {
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		CorsConfiguration config = new CorsConfiguration();
		config.setAllowCredentials(true);
//		config.addAllowedOriginPattern("http://localhost:3000/"); // frontend URL for testing
//		config.addAllowedOrigin("http://localhost:3000/");
		config.addAllowedOriginPattern("*");
		config.addAllowedHeader("*");
		config.addAllowedMethod("*");
		source.registerCorsConfiguration("/**", config);
		return new CorsFilter(source);
	}
}
