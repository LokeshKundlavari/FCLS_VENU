
//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: XXXXXXX															// 
//	Company				: FINEXCORE Software Solutions												// 
//	Written by				: Lakshit Sharma														// 
//	Written on				: 13-Feb-2024																// 
//	Code Review by			: Code reviewed name													// 
//	Code Review on			: Review on date in DD-MMM-YYYY											// 
//	Description				: Description of the program/class/routine								// 
//																									// 
//**************************************************************************************************// 
package com.finexcore.fcls.usc.data.model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
 
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
 
public class AssociationActiveDTO<T> {
 
	private T object;
	private String isActive;
 
}
