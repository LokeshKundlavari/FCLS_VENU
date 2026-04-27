//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ObjectEventStatusService.java       		  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 07June2024                                  //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.entity.ObjectEventStatus;
import com.finexcore.fcls.usc.data.model.Response;

public interface ObjectEventStatusService extends CommonService<Response, ObjectEventStatus> {

    public ObjectEventStatus getStatusByStep(String moduleCode, String subModuleCode, String stepCode);

}