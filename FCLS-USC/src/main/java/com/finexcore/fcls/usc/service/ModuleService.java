//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ModuleService.java                          //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 18Dec2023                                   //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.entity.Modules;
import com.finexcore.fcls.usc.data.model.Response;
import org.springframework.http.ResponseEntity;

public interface ModuleService extends CommonService<Response, Modules> {

    public ResponseEntity<Response> moduleDataGroups(Object req);

}