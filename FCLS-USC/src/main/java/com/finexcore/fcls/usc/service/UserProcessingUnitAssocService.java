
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
package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.model.Response;

public interface UserProcessingUnitAssocService {

	Response createUserPorcessingUnitAssociation(Object object);
	
	Response markMainNotMainUserProcessingUnitAssoc(Object object);
	
	Response getProcessingUnitsBasedOnUserRids(Object object);
	
	Response getUsersBasedOnProcessingUnitRids(Object object);
	
	Response deleteUserPorcessingUnitAssociation(Object object);
}
