//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamRepository							  //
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

public interface TeamRepository extends GenericRepository<Team>{
	
	Team findByTeamCode(String teamCode);
	List<Team> findByIsActive(String value);
	


}
