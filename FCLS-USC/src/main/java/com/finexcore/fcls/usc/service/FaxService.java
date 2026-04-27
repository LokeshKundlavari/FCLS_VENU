//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : FclsUtilitiesService.java                   //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 15June2024                                  //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.entity.FaxRequest;

public interface FaxService {

    public String sendFax(FaxRequest faxRequest);

}