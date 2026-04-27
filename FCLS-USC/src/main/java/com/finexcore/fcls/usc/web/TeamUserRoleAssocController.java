//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : TeamUserRoleAssocController				  //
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

import com.finexcore.fcls.usc.data.entity.TeamUserRoleAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.TeamUserRoleAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/teamUserrole")
@RestController
public class TeamUserRoleAssocController extends GenericController<TeamUserRoleAssoc> {

	private final TeamUserRoleAssocService teamUserRoleAssocService;

	public TeamUserRoleAssocController(GenericRepository<TeamUserRoleAssoc> repository,
			TeamUserRoleAssocService teamUserRoleAssocService) {
		super(repository);
		this.teamUserRoleAssocService = teamUserRoleAssocService;
	}

	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createAssociations(
			@RequestBody Object teamUserRoleAssocs) {
		return ResponseEntity.ok().body(this.teamUserRoleAssocService.createTeamUserRoleAssociations(teamUserRoleAssocs));
	}

	@PostMapping("/getTeams")
	public ResponseEntity<Response> getTeamsBasedOnUserRoleRids(@RequestBody Object userRoleRids) {
		return ResponseEntity.ok().body(this.teamUserRoleAssocService.getTeamsBasedOnUserRoleRids(userRoleRids));
	}

	@PostMapping("/getUserroles")
	public ResponseEntity<Response> getUserRolesBasedOnTeamRids(@RequestBody Object teamRids) {
		return ResponseEntity.ok().body(this.teamUserRoleAssocService.getUserRolesBasedOnTeamRids(teamRids));
	}

	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteTeamUserRoleAssociations(@RequestBody Object teamUserRolesRids) {
		return ResponseEntity.ok().body(this.teamUserRoleAssocService.deleteTeamUserRoleAssocRids(teamUserRolesRids));
	}

}
