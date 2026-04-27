//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : SubModuleRepository.java                    //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 15Dec2023            						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.SubModules;

@Repository
public interface SubModuleRepository extends GenericRepository<SubModules> {

	List<SubModules> findByRidModule(String ridModule);
	SubModules findBySubModuleCodeAndRidModule(String subModuleCode, String ridModule);
	boolean existsByRidModuleAndRidSubModule(String moduleRid, String ridSubModule);
	boolean existsBySubModuleCode(String subModuleCode);
	boolean existsBySubModuleRidCode(String subModuleRidCode);
	
}
