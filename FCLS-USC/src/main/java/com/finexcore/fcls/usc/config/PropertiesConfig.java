//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : PropertiesConfig.java                       //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 31August2023                                //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : This class is to handle how to get values   //
//										  inside the application.properties	based on  //
//										  group names								  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.config;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import lombok.Data;

@Data
@Configuration
@ConfigurationProperties
@PropertySource(value = "classpath:application.properties")
public class PropertiesConfig {

	private Map<String, String> bo;
	private Map<String, String> swagger;
	private Map<String, String> ldap;
	private Map<String, Boolean> dap;
	private Map<String, String> password;
	private Map<String, String> user;
	private Map<String, String> liq;
	private String securityProfile;
	private Map<String, String> rateType;
	private Map<String, String> jwt;
	private Map<String, String> pricingOptions;
	private Map<String,String> rateBasis;

	public String getPackageName() {
		return bo.get("packageName");
	}

	public LocalDate getCurrentBusinessDate() {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		LocalDate localDate = LocalDate.parse(bo.get("currentBusinessDateProp"), formatter);
		return localDate;
	}

	public LocalDate getSpotDate() {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		LocalDate localDate = LocalDate.parse(bo.get("spotDateProp"), formatter);
		return localDate;
	}

}
