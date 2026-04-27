
//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: XXXXXXX															// 
//	Company				: FINEXCORE Software Solutions												// 
//	Written by				: Lakshit Sharma														// 
//	Written on				: 02-Jan-2024																// 
//	Code Review by			: Code reviewed name													// 
//	Code Review on			: Review on date in DD-MMM-YYYY											// 
//	Description				: Description of the program/class/routine								// 
//																									// 
//**************************************************************************************************// 
package com.finexcore.fcls.usc.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.UserProcessingUnitAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.UserProcessingUnitAssocService;


@CrossOrigin(origins = "*")
@RequestMapping("/userProcessing")
@RestController
public class UserProcessingUnitAssocController extends GenericController<UserProcessingUnitAssoc>{
	
	private final UserProcessingUnitAssocService userProcessingUnitAssocService;


	public UserProcessingUnitAssocController(GenericRepository<UserProcessingUnitAssoc> repository, UserProcessingUnitAssocService userProcessingUnitAssocService) {
		super(repository);
		this.userProcessingUnitAssocService = userProcessingUnitAssocService;
	}
	
	@PostMapping("/create")
	public ResponseEntity<Response> createUserProcessingUnitAssociation(@RequestBody Object userProcessingUnitAssoc) {
		return ResponseEntity.ok().body(this.userProcessingUnitAssocService.createUserPorcessingUnitAssociation(userProcessingUnitAssoc));
	}
	

	@PostMapping("/getProcessingUnit")
	public ResponseEntity<Response> getProcessingUnitsBasedOnUserRids(@RequestBody Object userRids) {
		return ResponseEntity.ok().body(this.userProcessingUnitAssocService.getProcessingUnitsBasedOnUserRids(userRids));
	}
	
	@PostMapping("/getUsers")
	public ResponseEntity<Response> getUsersBasedOnProcessingUnitRid(@RequestBody Object processingUnitRids) {
		return ResponseEntity.ok().body(this.userProcessingUnitAssocService.getUsersBasedOnProcessingUnitRids(processingUnitRids));
	}
	
	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteTeamTimeRegionAssociations(@RequestBody Object rids) {
		return ResponseEntity.ok().body(this.userProcessingUnitAssocService.deleteUserPorcessingUnitAssociation(rids));
	}
	
	@PostMapping("/markMain")
	public ResponseEntity<Response> markMainNotMainUserProcessingUnitAssoc(@RequestBody Object userProcessingUnitAssocRid) {
		return ResponseEntity.ok().body(this.userProcessingUnitAssocService.markMainNotMainUserProcessingUnitAssoc(userProcessingUnitAssocRid));
	}

}
