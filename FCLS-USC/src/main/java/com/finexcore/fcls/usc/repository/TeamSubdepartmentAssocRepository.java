//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamSubdepartmentAssocRepository			  //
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

import com.finexcore.fcls.usc.data.entity.SubDepartment;
import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.entity.TeamSubdepartmentAssoc;

public interface TeamSubdepartmentAssocRepository extends GenericRepository<TeamSubdepartmentAssoc> {

	TeamSubdepartmentAssoc findByTeamRidAndSubDepartmentRid(Team team, SubDepartment subDepartment);

	List<TeamSubdepartmentAssoc> findByTeamRid(Team team);

	List<TeamSubdepartmentAssoc> findBySubDepartmentRid(SubDepartment subDepartment);

}
