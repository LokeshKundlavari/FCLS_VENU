//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: LabelDictionaryService											// 
//	Company				        : FINEXCORE Software Solutions										// 
//	Written by				    : Lakshit Sharma													// 
//	Written on				    : 17-Jan-2024														// 
//	Code Review by			    : Code reviewed name												// 
//	Code Review on			    : Review on date in DD-MMM-YYYY									    // 
//	Description				    : Description of the program/class/routine							// 
//																									// 
//**************************************************************************************************// 
package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.entity.LabelDictionaryEntity;
import com.finexcore.fcls.usc.data.model.FetchLabelDictionaryDTO;
import com.finexcore.fcls.usc.data.model.Response;

public interface LabelDictionaryService extends CommonService<Response, LabelDictionaryEntity> {

	public Response fetchLabelDictionary(FetchLabelDictionaryDTO rids);

}
