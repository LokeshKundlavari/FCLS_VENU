//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : RestConfiguration                           //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Charm Bautista                              //
//     Written on                       : July2023                                    //
//     Code Review by                   : Waliu and Sylvanus                          //
//     Code Review on                   : 21Aug2023                                   //
//     Description                      : To load the Rest Template to call other     //
//										  APIs outside this application               //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class RestConfiguration {

	@Bean
	public RestTemplate restTemplate() {
		RestTemplate restTemplate = new RestTemplate();
		List<ClientHttpRequestInterceptor> interceptors = restTemplate.getInterceptors();
		if (CollectionUtils.isEmpty(interceptors)) {
			interceptors = new ArrayList<>();
		}
		restTemplate.setInterceptors(interceptors);
		return restTemplate;
	}


}
