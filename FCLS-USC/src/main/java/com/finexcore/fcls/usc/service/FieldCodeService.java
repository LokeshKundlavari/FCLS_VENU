//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: FieldCodeService													// 
//	Company				        : FINEXCORE Software Solutions										// 
//	Written by				    : Lakshit Sharma													// 
//	Written on				    : 03-Jan-2024														// 
//	Code Review by			    : Code reviewed name												// 
//	Code Review on			    : Review on date in DD-MMM-YYYY									    // 
//	Description				    : Description of the program/class/routine							// 
//																									// 
//**************************************************************************************************//
package com.finexcore.fcls.usc.service;

import java.io.IOException;
import java.text.ParseException;
import java.util.Map;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPathExpressionException;

import org.xml.sax.SAXException;

import com.finexcore.fcls.usc.data.model.Response;

public interface FieldCodeService {
	
//	Response getFieldCodesBasedOnModuleSubmoduleEvent(String moduleCode,String subModuleCode,String eventCode);
	Response getFieldCodesBasedOnModuleSubmoduleEventAndType(Object Object);

	Response getFieldCodesAndValues(String moduleCode, String subModuleCode, String eventCode, String ridBusinessObject,
			String ridType);
	
	public Response getFieldCodesAndValue(Object object) throws XPathExpressionException, ClassNotFoundException, InstantiationException, IllegalAccessException, ClassCastException, IOException, SAXException, ParserConfigurationException, ParseException ;

	public Map<String,Object> getPayLoadMap(String businessObjectRid);

}
