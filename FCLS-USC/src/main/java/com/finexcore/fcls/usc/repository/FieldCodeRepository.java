
//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: XXXXXXX															// 
//	Company				: FINEXCORE Software Solutions												// 
//	Written by				: Lakshit Sharma														// 
//	Written on				: 03-Jan-2024																// 
//	Code Review by			: Code reviewed name													// 
//	Code Review on			: Review on date in DD-MMM-YYYY											// 
//	Description				: Description of the program/class/routine								// 
//																									// 
//**************************************************************************************************// 
package com.finexcore.fcls.usc.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.FieldCodeEntity;


@Repository
public interface FieldCodeRepository  extends GenericRepository<FieldCodeEntity> {
	List<FieldCodeEntity> findByRidModuleAndRidSubModuleOrIsCommon(String moduleCode, String subModuleCode,String isCommon);
	List<FieldCodeEntity> findByRidModuleAndRidSubModuleAndIsCardView(String moduleCode, String subModuleCode, String isCardView);
	List<FieldCodeEntity> findByRidModuleAndRidSubModuleAndIsSplitView(String moduleCode, String subModuleCode, String isSplitView);
	List<FieldCodeEntity> findByRidModuleAndRidSubModuleAndIsOverView(String moduleCode, String subModuleCode, String isOverView);
	
	List<FieldCodeEntity> findByRidModuleAndRidSubModuleAndRidEvent(String moduleCode, String subModuleCode, String eventCode);
	List<FieldCodeEntity> findByRidModuleAndRidSubModuleAndFieldCodeTypeOrIsCommon(String moduleCode, String subModuleCode, String type,String isCommon);
	List<FieldCodeEntity> findByRidModuleAndRidSubModuleAndRidEventAndFieldCodeType(String moduleCode, String subModuleCode, String eventCode,String type);
	List<FieldCodeEntity> findByRidModuleAndRidSubModuleAndFieldCodeTypeAndIsCardView(String moduleCode, String subModuleCode,String type, String isCardView);
	List<FieldCodeEntity> findByRidModuleAndRidSubModuleAndFieldCodeTypeAndIsSplitView(String moduleCode, String subModuleCode,String type, String isSplitView);
	List<FieldCodeEntity> findByRidModuleAndRidSubModuleAndFieldCodeTypeAndIsOverView(String moduleCode, String subModuleCode,String type, String isOverView);

}