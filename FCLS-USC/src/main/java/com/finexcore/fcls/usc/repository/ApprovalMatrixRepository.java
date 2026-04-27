//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ApprovalMatrixRepository.java               //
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

import com.finexcore.fcls.usc.data.entity.ApprovalMatrix;

@Repository
public interface ApprovalMatrixRepository extends GenericRepository<ApprovalMatrix> {
	
	boolean existsByCode(String code);
	ApprovalMatrix findFirstByRidSubModuleAndRidEventStep(String ridSubModule, String ridEventStep);
	List<ApprovalMatrix> findByRidSubModuleAndRidWorkflow(String ridSubModule, String ridWorkflow);
	List<ApprovalMatrix> findByRidWorkflow(String ridWorkflow);

}
