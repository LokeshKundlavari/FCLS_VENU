//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamBranchAssocService					  //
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

public interface TeamBranchAssocService {

	Response createTeamBranchAssociations(Object teamBranchAssocs);

	Response getTeamsBasedOnBranchRids(Object object);

	Response getBranchesBasedOnTeamRids(Object object);

	Response deleteTeamBranchAssocRids(Object object);

}
