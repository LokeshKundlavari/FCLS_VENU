//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ApprovalMatrixService.java                  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 18Dec2023                                   //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.entity.ApprovalMatrix;
import com.finexcore.fcls.usc.data.model.Response;

public interface ApprovalMatrixService extends CommonService<Response, ApprovalMatrix> {
	
	Response getFilteredApprovalMatrix(Object object);
	
	Response updateBusinessObjectStatus(Object object);

	Response generateOrderNumber(Object object);
	
}