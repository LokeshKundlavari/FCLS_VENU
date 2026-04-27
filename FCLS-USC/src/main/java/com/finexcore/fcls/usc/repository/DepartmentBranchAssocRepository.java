//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : DepartmentBranchAssocRepository			  //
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
import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.DepartmentBranchAssoc;

public interface DepartmentBranchAssocRepository extends GenericRepository<DepartmentBranchAssoc> {

	DepartmentBranchAssoc findByBranchRidAndDepartmentRid(Branch branchRid, Department departmentRid);

	List<DepartmentBranchAssoc> findByBranchRid(Branch branchRid);

	List<DepartmentBranchAssoc> findByDepartmentRid(Department departmentRid);

}
