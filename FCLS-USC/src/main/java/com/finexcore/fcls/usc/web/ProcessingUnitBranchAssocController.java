//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : ProcessingUnitBranchAssocController		  //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 18Dec2023                                   //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   : (Review on date)                            //
//     Description                      : Controller class where it declares all the  //
//										  available API end-points                    //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.ProcessingUnitBranchAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.ProcessingUnitBranchAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/processingBranch")
@RestController
public class ProcessingUnitBranchAssocController extends GenericController<ProcessingUnitBranchAssoc> {

	private final ProcessingUnitBranchAssocService processingUnitBranchAssocService;
	
	public ProcessingUnitBranchAssocController(GenericRepository<ProcessingUnitBranchAssoc> repository, ProcessingUnitBranchAssocService processingUnitBranchAssocService) {
		super(repository);
		this.processingUnitBranchAssocService = processingUnitBranchAssocService;
	}

	@PostMapping("/create")
	public ResponseEntity<Response> createProcessingUnitBranchAssociation(@RequestBody Object processingUnitBranchAssoc) {
		return ResponseEntity.ok().body(this.processingUnitBranchAssocService.createProcessingUnitBranchAssociation(processingUnitBranchAssoc));
	}

	@PostMapping("/actOrInact")
	public ResponseEntity<Response> activateInactivateProcessingUnitBranchAssociation(@RequestBody Object processingUnitBranchAssoc) {
		return ResponseEntity.ok(this.processingUnitBranchAssocService.activateInactivateProcessingUnitBranchAssociation(processingUnitBranchAssoc));
	}

	@PostMapping("/getProcessingUnit")
	public ResponseEntity<Response> getProcessingUnitsBasedOnBranchRids(@RequestBody Object branchRids) {
		return ResponseEntity.ok().body(this.processingUnitBranchAssocService.getProcessingUnitsBasedOnBranchRids(branchRids));
	}
	
	@PostMapping("/getBranches")
	public ResponseEntity<Response> getBranchesBasedOnProcessingUnitRid(@RequestBody Object processingUnitRids) {
		return ResponseEntity.ok().body(this.processingUnitBranchAssocService.getBranchesBasedOnProcessingUnitRid(processingUnitRids));
	}
	
	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteTeamTimeRegionAssociations(@RequestBody Object rids) {
		return ResponseEntity.ok(this.processingUnitBranchAssocService.deleteProcessingUnitBranchAssociations(rids));
	}
}
