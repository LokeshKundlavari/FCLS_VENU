//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : TeamUserAssocController					  //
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

import com.finexcore.fcls.usc.data.entity.TeamUserAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.TeamUserAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/teamUser")
@RestController
public class TeamUserAssocController extends GenericController<TeamUserAssoc> {

	private final TeamUserAssocService teamUserAssocService;

	public TeamUserAssocController(GenericRepository<TeamUserAssoc> repository,
			TeamUserAssocService teamUserAssocService) {
		super(repository);
		this.teamUserAssocService = teamUserAssocService;

	}

	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createAssociations(@RequestBody Object teamUserAssocs) {
		return ResponseEntity.ok().body(this.teamUserAssocService.createTeamUserAssociations(teamUserAssocs));
	}

	@PostMapping("/getTeams")
	public ResponseEntity<Response> getTeamsBasedOnUser(@RequestBody Object userRids) {
		return ResponseEntity.ok().body(this.teamUserAssocService.getTeamsBasedOnUserRids(userRids));
	}

	@PostMapping("/getUsers")
	public ResponseEntity<Response> getUsersBasedOnTeam(@RequestBody Object userRids) {
		return ResponseEntity.ok().body(this.teamUserAssocService.getUsersBasedOnTeamRids(userRids));
	}

	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteTeamUserAssociations(@RequestBody Object rids) {
		return ResponseEntity.ok().body(this.teamUserAssocService.deleteTeamUserAssocRids(rids));
	}

}
