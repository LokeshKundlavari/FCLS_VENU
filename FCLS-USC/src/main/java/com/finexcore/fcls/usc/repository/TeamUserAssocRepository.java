//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamUserAssocRepository					  //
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
import com.finexcore.fcls.usc.data.entity.TeamUserAssoc;
import com.finexcore.fcls.usc.data.entity.UsersEntity;

public interface TeamUserAssocRepository extends GenericRepository<TeamUserAssoc>{
	
	TeamUserAssoc findByTeamRidAndUserRid(Team team,UsersEntity user);
	List<TeamUserAssoc> findByTeamRid(Team team);
	List<TeamUserAssoc> findByUserRid(UsersEntity user);
	

}
