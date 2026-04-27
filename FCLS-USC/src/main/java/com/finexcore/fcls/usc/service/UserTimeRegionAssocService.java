//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserTimeRegionAssocService				  //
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

public interface UserTimeRegionAssocService {

	Response createUserTimeRegionAssociations(Object object);

	Response markAsUserMainTimeRegion(Object object);

	Response getTimeRegionsBasedOnUserRids(Object object);

	Response getUsersBasedOnTimeRegionRids(Object object);	

	Response deleteUserTimeRegionAssociations(Object object);
}
