//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserFunctionRepository					  //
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

import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.UserFunction;

@Repository
public interface UserFunctionRepository extends GenericRepository<UserFunction> {

//	UserFunction findByModuleCodeAndBusinessObjectCodeAndEventCodeAndEventStepCode(String moduleCode,String businessObjectCode,String eventCode,String eventStepCode);
//	
//	boolean existsByUiFunctionCodeOrUiActionCodeOrUiSectionCode(String uiFunctionCode,String uiActionCode, String uiSectionCode);
//	
	
	List<UserFunction> findByIsActive(String value);
	
	boolean existsByFunctionCode(String functionCode);
	
	UserFunction findByModuleRidAndSubModuleRidAndEventRidAndFunctionType(String moduleRid,String subModuleRid,String eventRid,String functionType);
	
	UserFunction findByFunctionCode(String functionCode);
}
