//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ProcessingUnitService						  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 20 Dec 2023                                 //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.model.Response;

public interface ProcessingUnitService {

	Response createProcessingUnit(Object processingUnit);

	Response validateProcessingUnit(Object processingUnits);

	Response activateInactivateProcessingUnit(Object processingUnitReq);

	Response getAllProcessingUnitByBankRid(Object bankRids);

	Response markAsMainProcessingUnit(Object processingUnitRid);

	Response getAllProcessingUnits(Object processingUnit);

	Response getProcessingUnitInquireData(Object object);

	Response getFilteredProcessingUnits(Object object);

	Response initiateUpdate(Object object);

	Response completeUpdate(Object object);

	Response compareObjects(Object object);

	Response updateBusinessObjectStatus(Object object);

}
