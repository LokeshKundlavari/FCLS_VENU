//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : FclsUtilitiesService.java                   //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 09March2024                                 //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.model.Response;

public interface FclsUtilitiesService {

	Response getCountryDetails(Object request);

	Response getLocationDetails(Object request);

	Response getCountries(Object object);

	Response getLocation(Object object);

	Response ldapConnection(Object object);

}