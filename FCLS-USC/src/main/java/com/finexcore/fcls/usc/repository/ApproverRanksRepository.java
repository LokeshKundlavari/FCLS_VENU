//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ApproverRanksRepository.java                //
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

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.ApproverRanks;

@Repository
public interface ApproverRanksRepository extends GenericRepository<ApproverRanks> {
	
	List<ApproverRanks> findByRidApprovalMatrix(String ridApprovalMatrix);

    void deleteByRidApprovalMatrix(String ridApprovalMatrix);

    @Query("SELECT e FROM ApproverRanks e WHERE e.ridApprovalMatrix = :ridApprovalMatrix AND e.approverSeqNo = :approverSeqNo")
    ApproverRanks getApproverBySeqNo(@Param("ridApprovalMatrix") String ridApprovalMatrix, Integer approverSeqNo);

}