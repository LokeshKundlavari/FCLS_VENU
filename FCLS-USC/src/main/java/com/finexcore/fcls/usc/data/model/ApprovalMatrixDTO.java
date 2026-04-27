//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: ApprovalMatrixDTO			 										// 
//	Company				        : FINEXCORE Software Solutions										// 
//	Written by				    : Lakshit Sharma													// 
//	Written on				    : 25-Jan-2024														// 
//	Code Review by			    : Code reviewed name												// 
//	Code Review on			    : Review on date in DD-MMM-YYYY									    // 
//	Description				    : Description of the program/class/routine							// 
//																									// 
//**************************************************************************************************//
package com.finexcore.fcls.usc.data.model;

import java.util.List;

import com.finexcore.fcls.usc.data.entity.ApprovalMatrix;
import com.finexcore.fcls.usc.data.entity.ApproverRanks;

import lombok.Data;

@Data
public class ApprovalMatrixDTO {

	ApprovalMatrix approvalMatrix;
	List<ApproverRanks> approvalRankListData;

}
