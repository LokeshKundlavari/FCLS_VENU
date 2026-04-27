//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: ApprovalMatrixDTO			 										// 
//	Company				        : FINEXCORE Software Solutions										// 
//	Written by				    : Lakshit Sharma													// 
//	Written on				    : 17-Jan-2024														// 
//	Code Review by			    : Code reviewed name												// 
//	Code Review on			    : Review on date in DD-MMM-YYYY									    // 
//	Description				    : Description of the program/class/routine							// 
//																									// 
//**************************************************************************************************//
package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class FetchLabelDictionaryDTO {
	private String ridModule;
	private String ridSubModule;
	private String ridProduct;
	private String ridSubProduct;
	private String ridBranch;
	private String ridTimeRegion;
	private String ridDepartment;
	private String ridEvent;
}
