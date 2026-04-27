//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : TimeRegionController						  //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 18Dec2023	                                  //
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

import com.finexcore.fcls.usc.data.entity.TimeRegion;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.TimeRegionService;

@CrossOrigin(origins = "*")
@RequestMapping("/timeRegion")
@RestController
public class TimeRegionController extends GenericController<TimeRegion> {

	private final TimeRegionService timeRegionService;

	public TimeRegionController(GenericRepository<TimeRegion> repository, TimeRegionService timeRegionService) {
		super(repository);
		this.timeRegionService = timeRegionService;
	}

	@PostMapping("/validateTimeregion")
	public ResponseEntity<Response> validateTimeregion(@RequestBody Object timeRegion) {
		return ResponseEntity.ok().body(this.timeRegionService.validateTimeregion(timeRegion));
	}

	@PostMapping("/createTimeRegions")
	public Response createTimeRegion(@RequestBody Object timeRegion) {
		return this.timeRegionService.createTimeRegion(timeRegion);
	}

	@PostMapping("/actOrInact")
	public ResponseEntity<Response> actInactTimeRegion(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.timeRegionService.activateInactivateTimeRegion(object));
	}

	@PostMapping("/getTimeRegionBasedOnBank")
	public ResponseEntity<Response> getTimeRegionsBasedOnBank(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.timeRegionService.getTimeRegionsBasedOnBank(object));
	}

	@PostMapping("/getAllTimeRegions")
	public ResponseEntity<Response> getAllTimeRegions(@RequestBody Object filterType) {
		return ResponseEntity.ok().body(this.timeRegionService.getAllTimeRegions(filterType));
	}

	@PostMapping("/getFilteredTimeRegions")
	public ResponseEntity<Response> getFilteredTimeRegions(@RequestBody Object object) {
		return ResponseEntity.ok(this.timeRegionService.getFilteredTimeRegions(object));
	}

	@PostMapping("/getTimeRegionInquireData")
	public ResponseEntity<Response> getTimeRegionInquireData(@RequestBody Object object) {
		return ResponseEntity.ok(this.timeRegionService.getTimeRegionInquireData(object));
	}

	@PostMapping("/initiateUpdateTimeRegion")
	public ResponseEntity<Response> initiateUpdateTimeRegion(@RequestBody Object object) {
		return ResponseEntity.ok(this.timeRegionService.initiateUpdate(object));
	}

	@PostMapping("/completeUpdateTimeRegion")
	public ResponseEntity<Response> completeUpdateTimeRegion(@RequestBody Object object) {
		return ResponseEntity.ok(this.timeRegionService.completeUpdate(object));
	}

	@PostMapping("compareTimeRegionInquireDTO")
	public ResponseEntity<Response> compareTimeRegionInquireDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.timeRegionService.compareObjects(object));
	}

	@PostMapping("/updateBusinessObjectStatus")
	public ResponseEntity<Response> updateBusinessObjectStatus(@RequestBody Object object) {
		return ResponseEntity.ok(this.timeRegionService.updateBusinessObjectStatus(object));
	}

}
