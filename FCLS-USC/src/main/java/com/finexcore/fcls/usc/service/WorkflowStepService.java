//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : WorkflowStepService.java                    //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 20Dec2023                                   //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.entity.WorkflowSteps;
import com.finexcore.fcls.usc.data.model.Response;

public interface WorkflowStepService extends CommonService<Response, WorkflowSteps> {

    public Response getApprovalSteps(Object req);

}