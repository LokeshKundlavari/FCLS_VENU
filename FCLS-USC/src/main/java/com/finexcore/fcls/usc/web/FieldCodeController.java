//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: FieldCodeController		 										// 
//	Company				        : FINEXCORE Software Solutions										// 
//	Written by				    : Lakshit Sharma													// 
//	Written on				    : 03-Jan-2024														// 
//	Code Review by			    : Code reviewed name												// 
//	Code Review on			    : Review on date in DD-MMM-YYYY									    // 
//	Description				    : Description of the program/class/routine							// 
//																									// 
//**************************************************************************************************//
package com.finexcore.fcls.usc.web;

import java.io.IOException;
import java.text.ParseException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPathExpressionException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.xml.sax.SAXException;

import com.finexcore.fcls.usc.data.entity.FieldCodeEntity;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.FieldCodeService;

import io.swagger.v3.oas.annotations.tags.Tag;

@CrossOrigin(origins = "*")
@RequestMapping("/fieldCode")
@RestController
@Tag(name = "Field Code APIs", description = "Endpoints for Field Code Rotuines")
public class FieldCodeController extends GenericController<FieldCodeEntity> {

	@Autowired
	private FieldCodeService fieldCodeService;

	public FieldCodeController(GenericRepository<FieldCodeEntity> repository, FieldCodeService fieldCodeService) {
		super(repository);
		this.fieldCodeService = fieldCodeService;
	}

//	@PostMapping("/getFieldCodes")	
//	public ResponseEntity<Response> getFieldCodesBasedOnModuleSubmoduleEvent(@RequestParam String moduleCode, @RequestParam String subModuleCode,@RequestParam(required=false) String eventCode) {
//		return ResponseEntity.ok(this.fieldCodeService.getFieldCodesBasedOnModuleSubmoduleEvent(moduleCode, subModuleCode, eventCode));
//	}

	@PostMapping("/getFieldCodes")
	public ResponseEntity<Response> getFieldCodesBasedOnModuleSubmoduleEventAndType(@RequestBody Object object) {
		return ResponseEntity.ok(this.fieldCodeService.getFieldCodesBasedOnModuleSubmoduleEventAndType(object));
	}

	@PostMapping("/getFieldCodesAndValues")
	public ResponseEntity<Response> getFieldCodesAndValues(@RequestParam String moduleCode,
			@RequestParam String subModuleCode, @RequestParam(required = false) String eventCode,
			String ridBusinessObject, String ridType) {
		return ResponseEntity.ok(this.fieldCodeService.getFieldCodesAndValues(moduleCode, subModuleCode, eventCode,
				ridBusinessObject, ridType));
	}
	
	@PostMapping("/getFieldCodeAndValue")
	public ResponseEntity<Response> getFieldCodeAndValue(@RequestBody Object object)
			throws XPathExpressionException, ClassNotFoundException, InstantiationException, IllegalAccessException,
			ClassCastException, IOException, SAXException, ParserConfigurationException, ParseException {
		return ResponseEntity.ok(this.fieldCodeService.getFieldCodesAndValue(object));
	}
	
}
