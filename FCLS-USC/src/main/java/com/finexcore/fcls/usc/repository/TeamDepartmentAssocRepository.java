//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamDepartmentAssocRepository				  //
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

import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.entity.TeamDepartmentAssoc;

public interface TeamDepartmentAssocRepository extends GenericRepository<TeamDepartmentAssoc> {

	TeamDepartmentAssoc findByTeamRidAndDepartmentRid(Team team, Department department);

	List<TeamDepartmentAssoc> findByTeamRid(Team team);

	List<TeamDepartmentAssoc> findByDepartmentRid(Department department);

}
