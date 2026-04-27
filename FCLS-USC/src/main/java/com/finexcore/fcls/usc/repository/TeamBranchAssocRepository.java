//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamBranchAssocRepository					  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.repository;

import java.util.List;

import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.entity.TeamBranchAssoc;

public interface TeamBranchAssocRepository extends GenericRepository<TeamBranchAssoc> {

	TeamBranchAssoc findByTeamRidAndBranchRid(Team team, Branch branch);

	List<TeamBranchAssoc> findByTeamRid(Team team);

	List<TeamBranchAssoc> findByBranchRid(Branch branch);

}
