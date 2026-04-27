//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamUserRoleAssocRepository				  //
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

import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.entity.TeamUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.UserRole;

public interface TeamUserRoleAssocRepository extends GenericRepository<TeamUserRoleAssoc> {

	TeamUserRoleAssoc findByTeamRidAndUserRoleRid(Team team, UserRole userRole);

	List<TeamUserRoleAssoc> findByTeamRid(Team team);

	List<TeamUserRoleAssoc> findByUserRoleRid(UserRole userRole);

}
