//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : TeamTimeRegionAssocController				  //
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

import com.finexcore.fcls.usc.data.entity.TeamTimeRegionAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.TeamTimeRegionAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/teamTimeregion")
@RestController
public class TeamTimeRegionAssocController extends GenericController<TeamTimeRegionAssoc> {

	private final TeamTimeRegionAssocService teamTimeRegionAssocService;

	public TeamTimeRegionAssocController(GenericRepository<TeamTimeRegionAssoc> repository,
			TeamTimeRegionAssocService teamTimeRegionAssocService) {
		super(repository);
		this.teamTimeRegionAssocService = teamTimeRegionAssocService;
	}

	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createAssociations(@RequestBody Object data) {
		return ResponseEntity.ok().body(this.teamTimeRegionAssocService.createTeamTimeRegionAssociations(data));
	}

	@PostMapping("/getTeams")
	public ResponseEntity<Response> getTeamsBasedOnTimeRegion(@RequestBody Object rids) {
		return ResponseEntity.ok().body(this.teamTimeRegionAssocService.getTeamsBasedOnTimeRegionRids(rids));
	}

	@PostMapping("/getTimeRegions")
	public ResponseEntity<Response> getTimeRegionsBasedOnTeam(@RequestBody Object rids) {
		return ResponseEntity.ok().body(this.teamTimeRegionAssocService.getTimeRegionsBasedOnTeamRids(rids));
	}

	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteTeamTimeRegionAssociations(@RequestBody Object rids) {
		return ResponseEntity.ok().body(this.teamTimeRegionAssocService.deleteTeamTimeRegionAssocRids(rids));
	}

}
