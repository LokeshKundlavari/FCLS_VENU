//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : ReferenceFormatController			          //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Lakshit Sharma                              //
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

import com.finexcore.fcls.usc.data.entity.ReferenceFormatEntity;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.ReferenceFormatService;

@CrossOrigin(origins = "*")
@RequestMapping("/referenceFormat")
@RestController
public class ReferenceFormatController extends GenericController<ReferenceFormatEntity> {

	private final ReferenceFormatService referenceFormatService;

	public ReferenceFormatController(GenericRepository<ReferenceFormatEntity> repository,
			ReferenceFormatService referenceFormatService) {
		super(repository);
		this.referenceFormatService = referenceFormatService;
	}

	@PostMapping("/createReferenceFormat")
	public ResponseEntity<Response> createReferenceFormat(@RequestBody Object registerReqDTO) {
		return ResponseEntity.ok().body(referenceFormatService.createReferenceFormat(registerReqDTO));
	}

	@PostMapping("/validateReferenceFormat")
	public ResponseEntity<Response> validateBank(@RequestBody Object obj) {
		return ResponseEntity.ok().body(this.referenceFormatService.validateReferenceFormat(obj));
	}

	@PostMapping("/generateReferenceNumber")
	public ResponseEntity<Response> generateReferenceNumber(@RequestBody Object registerReqDTO) {
		return ResponseEntity.ok().body(referenceFormatService.generateReferenceNumber(registerReqDTO));
	}

	@PostMapping("/getAllReferenceFormat")
	public ResponseEntity<Response> getAllReferenceFormat() {
		return ResponseEntity.ok().body(referenceFormatService.getAllReferenceFormat());
	}
	
	@PostMapping("/getReferenceFormatInquireData")
	public ResponseEntity<Response> getReferenceFormatInquireData(@RequestBody Object object) {
		return ResponseEntity.ok(this.referenceFormatService.getReferenceFormatInquireData(object));
	}

	@PostMapping("/updateBusinessObjectStatus")
	public ResponseEntity<Response> updateBusinessObjectStatus(@RequestBody Object object) {
		return ResponseEntity.ok(this.referenceFormatService.updateBusinessObjectStatus(object));
	}
	
	@PostMapping("/initiateUpdateBank")
	public ResponseEntity<Response> initiateUpdateBank(@RequestBody Object object) {
		return ResponseEntity.ok(this.referenceFormatService.initiateUpdate(object));
	}

	@PostMapping("/completeUpdateReferenceFormat")
	public ResponseEntity<Response> completeUpdateReferenceFormat(@RequestBody Object object) {
		return ResponseEntity.ok(this.referenceFormatService.completeUpdate(object));
	}
	
	@PostMapping("/compareBankInquireDTO")
	public ResponseEntity<Response> compareBankInquireDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.referenceFormatService.compareObjects(object));
	}
	
	@PostMapping("/getFilteredReferenceFormat")
	public ResponseEntity<Response> getFilteredReferenceFormat(@RequestBody Object object) {
		return ResponseEntity.ok(this.referenceFormatService.getFilteredReferenceFormat(object));
	}
}
