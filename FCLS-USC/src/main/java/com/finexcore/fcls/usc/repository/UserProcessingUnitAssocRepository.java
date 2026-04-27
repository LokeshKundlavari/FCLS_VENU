
//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: XXXXXXX															// 
//	Company				: FINEXCORE Software Solutions												// 
//	Written by				: Lakshit Sharma														// 
//	Written on				: 02-Jan-2024																// 
//	Code Review by			: Code reviewed name													// 
//	Code Review on			: Review on date in DD-MMM-YYYY											// 
//	Description				: Description of the program/class/routine								// 
//																									// 
//**************************************************************************************************// 
package com.finexcore.fcls.usc.repository;

import java.util.List;

import com.finexcore.fcls.usc.data.entity.ProcessingUnit;
import com.finexcore.fcls.usc.data.entity.UserProcessingUnitAssoc;
import com.finexcore.fcls.usc.data.entity.UsersEntity;

public interface UserProcessingUnitAssocRepository extends GenericRepository<UserProcessingUnitAssoc> {
	List<UserProcessingUnitAssoc> findByUserRid(UsersEntity usersEntity);
	List<UserProcessingUnitAssoc> findByProcessingUnitRid(ProcessingUnit processingUnitRid);
	UserProcessingUnitAssoc findByUserRidAndProcessingUnitRid(UsersEntity userEntity, ProcessingUnit processingUnitRid);
	UserProcessingUnitAssoc findByUserRidAndIsMainProcessingUnit(UsersEntity userEntity,String value);
}
