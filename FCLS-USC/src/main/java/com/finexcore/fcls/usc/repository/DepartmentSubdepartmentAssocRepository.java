//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : DepartmentSubdepartmentAssocRepository	  //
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
import com.finexcore.fcls.usc.data.entity.DepartmentSubdepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.SubDepartment;

public interface DepartmentSubdepartmentAssocRepository extends GenericRepository<DepartmentSubdepartmentAssoc> {
	DepartmentSubdepartmentAssoc findByDepartmentRidAndSubDepartmentRid(Department departmentRid,
			SubDepartment subDepartmentRid);

	List<DepartmentSubdepartmentAssoc> findByDepartmentRid(Department departmentRid);

	List<DepartmentSubdepartmentAssoc> findBySubDepartmentRid(SubDepartment subDepartmentRid);
}
