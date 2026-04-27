//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : ProcessingUnitController			          //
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

import com.finexcore.fcls.usc.data.entity.ProcessingUnit;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.ProcessingUnitService;

@CrossOrigin(origins = "*")
@RequestMapping("/processingunit")
@RestController
public class ProcessingUnitController extends GenericController<ProcessingUnit> {

	private final ProcessingUnitService processingUnitService;

	public ProcessingUnitController(GenericRepository<ProcessingUnit> repository,
			ProcessingUnitService processingUnitService) {
		super(repository);
		this.processingUnitService = processingUnitService;
	}

	@PostMapping("/create")
	public ResponseEntity<Response> createProcessingUnit(@RequestBody Object processingUnit) {
		return ResponseEntity.ok().body(this.processingUnitService.createProcessingUnit(processingUnit));
	}

	@PostMapping("/validate")
	public ResponseEntity<Response> validateProcessingUnit(@RequestBody Object processingUnit) {
		return ResponseEntity.ok().body(this.processingUnitService.validateProcessingUnit(processingUnit));
	}

	@PostMapping("/actOrInact")
	public ResponseEntity<Response> activateInactivateProcessingUnit(@RequestBody Object processingUnitReq) {
		return ResponseEntity.ok(this.processingUnitService.activateInactivateProcessingUnit(processingUnitReq));
	}

	@PostMapping("/getProcessingUnit")
	public ResponseEntity<Response> getAllProcessingUnitByBankRid(@RequestBody Object bankRids) {
		return ResponseEntity.ok().body(this.processingUnitService.getAllProcessingUnitByBankRid(bankRids));
	}

	@PostMapping("/markMain")
	public ResponseEntity<Response> markAsMainUserTimeRegionAssociation(@RequestBody Object processingUnitRid) {
		return ResponseEntity.ok(this.processingUnitService.markAsMainProcessingUnit(processingUnitRid));
	}

	@PostMapping("/getAllProcessingUnit")
	public ResponseEntity<Response> getAllProcessingUnits(@RequestBody Object processingUnit) {
		return ResponseEntity.ok().body(this.processingUnitService.getAllProcessingUnits(processingUnit));
	}

	@PostMapping("/getProcessingUnitInquireData")
	public ResponseEntity<Response> getProcessingUnitInquireData(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.processingUnitService.getProcessingUnitInquireData(object));
	}

	@PostMapping("/getFilteredProcessingUnits")
	public ResponseEntity<Response> getFilteredProcessingUnits(@RequestBody Object object) {
		return ResponseEntity.ok(this.processingUnitService.getFilteredProcessingUnits(object));
	}

	@PostMapping("/updateBusinessObjectStatus")
	public ResponseEntity<Response> updateBusinessObjectStatus(@RequestBody Object object) {
		return ResponseEntity.ok(this.processingUnitService.updateBusinessObjectStatus(object));
	}
	
	@PostMapping("/initiateUpdateProcessingUnit")
	public ResponseEntity<Response> initiateUpdateProcessingUnit(@RequestBody Object object) {
		return ResponseEntity.ok(this.processingUnitService.initiateUpdate(object));
	}

	@PostMapping("/completeUpdateProcessingUnit")
	public ResponseEntity<Response> completeUpdateProcessingUnit(@RequestBody Object object) {
		return ResponseEntity.ok(this.processingUnitService.completeUpdate(object));
	}
	
	@PostMapping("/compareProcessingUnitInquireDTO")
	public ResponseEntity<Response> compareProcessingUnitInquireDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.processingUnitService.compareObjects(object));
	}

}
