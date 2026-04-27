//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : TimeRegionUserRoleAssocController			  //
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

import com.finexcore.fcls.usc.data.entity.TimeRegionUserRoleAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.TimeRegionUserRoleAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/timeregionUserrole")
@RestController
public class TimeRegionUserRoleAssocController extends GenericController<TimeRegionUserRoleAssoc> {

	private final TimeRegionUserRoleAssocService timeRegionUserRoleAssocService;

	public TimeRegionUserRoleAssocController(GenericRepository<TimeRegionUserRoleAssoc> repository,
			TimeRegionUserRoleAssocService timeRegionUserRoleAssocService) {
		super(repository);
		this.timeRegionUserRoleAssocService = timeRegionUserRoleAssocService;
	}

	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createAssociations(
			@RequestBody Object timeRegionUserRoleAssocs) {
		return ResponseEntity
				.ok().body(this.timeRegionUserRoleAssocService.createTimeRegionUserRoleAssociations(timeRegionUserRoleAssocs));
	}

	@PostMapping("/getUserRoles")
	public ResponseEntity<Response> getUserRolesBasedOnTimeRegions(@RequestBody Object timeRegionRids) {
		return ResponseEntity.ok().body(this.timeRegionUserRoleAssocService.getUserRolesBasedOnTimeRegionRids(timeRegionRids));
	}

	@PostMapping("/getTimeregions")
	public ResponseEntity<Response> getTimeRegionsBasedOnUserRoles(@RequestBody Object userRoleRids) {
		return ResponseEntity.ok().body(this.timeRegionUserRoleAssocService.getTimeRegionsBasedOnUserRoleRids(userRoleRids));
	}

	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteTimeRegionUserRoleAssociations(
			@RequestBody Object timeRegionUserRoleAssocRids) {
		return ResponseEntity.ok().body(
				this.timeRegionUserRoleAssocService.deleteTimeRegionUserRoleAssociations(timeRegionUserRoleAssocRids));
	}

}
