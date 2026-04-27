//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : LocationDetails.java                        //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 24April2024                                 //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Declaration of objects to create/read data  // 
//										  in JSON format to perform transaction		  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class LocationDetails {

	private String countryCode;
	private String locationCode;
	private String locationDesc;
	
}
