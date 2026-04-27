//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamService								  //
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

public interface TeamService {

	Response createTeam(Object object);

	Response activateOrInactivateTeam(Object object);

	Response getAllTeams(Object object);

	Response fetchTeams(Object object);

	Response validateTeams(Object object);

	Response getTeamInquireData(Object object);

	Response getFilteredTeams(Object object);

	Response initiateUpdate(Object object);

	Response completeUpdate(Object object);

	Response compareObjects(Object object);

	Response updateBusinessObjectStatus(Object object);

}
