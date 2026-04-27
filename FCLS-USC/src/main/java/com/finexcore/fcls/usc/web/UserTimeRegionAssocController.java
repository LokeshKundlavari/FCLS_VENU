//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserTimeRegionAssocController				  //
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

import com.finexcore.fcls.usc.data.entity.UserTimeRegionAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.UserTimeRegionAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/userTimeregion")
@RestController
public class UserTimeRegionAssocController extends GenericController<UserTimeRegionAssoc> {

	private final UserTimeRegionAssocService userTimeRegionAssocService;

	public UserTimeRegionAssocController(GenericRepository<UserTimeRegionAssoc> repository,
			UserTimeRegionAssocService userTimeRegionAssocService) {
		super(repository);
		this.userTimeRegionAssocService = userTimeRegionAssocService;

	}

	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createAssociations(
			@RequestBody Object userTimeRegionAssocs) {
		return ResponseEntity
				.ok().body(this.userTimeRegionAssocService.createUserTimeRegionAssociations(userTimeRegionAssocs));
	}

	@PostMapping("/getUsers")
	public ResponseEntity<Response> getUserBasedOnTimeRegionsRids(@RequestBody Object timeRegionRids) {
		return ResponseEntity.ok().body(this.userTimeRegionAssocService.getUsersBasedOnTimeRegionRids(timeRegionRids));
	}

	@PostMapping("/getTimeRegions")
	public ResponseEntity<Response> getTimeRegionsBasedOnUserRids(@RequestBody Object userRids) {
		return ResponseEntity.ok().body(this.userTimeRegionAssocService.getTimeRegionsBasedOnUserRids(userRids));
	}

	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteUserTimeRegionAssociations(@RequestBody Object userTimeRegionRids) {
		return ResponseEntity.ok().body(this.userTimeRegionAssocService.deleteUserTimeRegionAssociations(userTimeRegionRids));
	}

	@PostMapping("/markMain")
	public ResponseEntity<Response> markAsMainUserTimeRegionAssociation(@RequestBody Object userTimeRegionRid) {
		return ResponseEntity.ok().body(this.userTimeRegionAssocService.markAsUserMainTimeRegion(userTimeRegionRid));
	}

//	@PatchMapping("/markBehalf")
//	public ResponseEntity<Response> markAsBehalfOfUserTimeRegionAssociation(@RequestParam String userTimeRegionRid,
//			@RequestParam String actType) {
//		return ResponseEntity
//				.ok(this.userTimeRegionAssocService.markOrUnmarkAsUserBehalfOfTimeRegion(userTimeRegionRid, actType));
//	}

}
