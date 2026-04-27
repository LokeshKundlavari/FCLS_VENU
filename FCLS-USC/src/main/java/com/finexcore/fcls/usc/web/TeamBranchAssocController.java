//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : TeamBranchAssocController			          //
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

import com.finexcore.fcls.usc.data.entity.TeamBranchAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.TeamBranchAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/teamBranch")
@RestController
public class TeamBranchAssocController extends GenericController<TeamBranchAssoc> {

	private final TeamBranchAssocService teamBranchAssocService;

	public TeamBranchAssocController(GenericRepository<TeamBranchAssoc> repository,
			TeamBranchAssocService teamBranchAssocService) {
		super(repository);
		this.teamBranchAssocService = teamBranchAssocService;
	}

	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createAssociations(
			@RequestBody Object teamBranchAssocs) {
		return ResponseEntity.ok().body(this.teamBranchAssocService.createTeamBranchAssociations(teamBranchAssocs));
	}

	@PostMapping("/getTeams")
	public ResponseEntity<Response> getTeamsBasedOnBranchRids(@RequestBody Object teamRids) {
		return ResponseEntity.ok().body(this.teamBranchAssocService.getTeamsBasedOnBranchRids(teamRids));
	}

	@PostMapping("/getBranches")
	public ResponseEntity<Response> getBranchesBasedOnTeamRids(@RequestBody Object branchRids) {
		return ResponseEntity.ok().body(this.teamBranchAssocService.getBranchesBasedOnTeamRids(branchRids));
	}

	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteTeamBranchAssociations(@RequestBody Object rids) {
		return ResponseEntity.ok().body(this.teamBranchAssocService.deleteTeamBranchAssocRids(rids));
	}

}
