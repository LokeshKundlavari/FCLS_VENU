//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamTimeRegionAssocRepository				  //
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
import com.finexcore.fcls.usc.data.entity.TeamTimeRegionAssoc;
import com.finexcore.fcls.usc.data.entity.TimeRegion;

public interface TeamTimeRegionAssocRepository extends GenericRepository<TeamTimeRegionAssoc>{
	
	TeamTimeRegionAssoc findByTeamRidAndTimeRegionRid(Team team,TimeRegion timeRegion);
	List<TeamTimeRegionAssoc> findByTimeRegionRid(TimeRegion timeRegion);
	List<TeamTimeRegionAssoc> findByTeamRid(Team team);

}
