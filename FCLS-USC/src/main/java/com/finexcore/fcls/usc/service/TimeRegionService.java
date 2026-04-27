//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TimeRegionService							  //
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

public interface TimeRegionService {

	Response createTimeRegion(Object object);

	Response validateTimeregion(Object timeRegion);

	Response activateInactivateTimeRegion(Object object);

	Response getTimeRegionsBasedOnBank(Object object);

	Response getAllTimeRegions(Object object);

	Response getTimeRegionInquireData(Object object);

	Response getFilteredTimeRegions(Object object);

	Response initiateUpdate(Object object);

	Response completeUpdate(Object object);

	Response compareObjects(Object object);

	Response updateBusinessObjectStatus(Object object);

}
