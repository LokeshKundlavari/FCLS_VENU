//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: LabelDictionaryRepository 										// 
//	Company				        : FINEXCORE Software Solutions										// 
//	Written by				    : Lakshit Sharma													// 
//	Written on				    : 17-Jan-2024														// 
//	Code Review by			    : Code reviewed name												// 
//	Code Review on			    : Review on date in DD-MMM-YYYY									    // 
//	Description				    : Description of the program/class/routine							// 
//																									// 
//**************************************************************************************************//
package com.finexcore.fcls.usc.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.LabelDictionaryEntity;

@Repository
public interface LabelDictionaryRepository extends GenericRepository<LabelDictionaryEntity> {
	
	List<LabelDictionaryEntity> findByRidModuleAndRidSubModuleAndRidProductAndRidSubProductAndRidBranchAndRidTimeRegionAndRidDepartmentAndRidEvent(
			String ridModule, String ridSubModule, String ridProduct, String ridSubProduct, String ridBranch,
			String ridTimeRegion, String ridDepartment, String ridEvent);

}
