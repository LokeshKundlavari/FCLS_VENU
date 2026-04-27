//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : TeamSubdepartmentAssocController			  //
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

import com.finexcore.fcls.usc.data.entity.TeamSubdepartmentAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.TeamSubdepartmentAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/teamSubdept")
@RestController
public class TeamSubdepartmentAssocController extends GenericController<TeamSubdepartmentAssoc> {

	private final TeamSubdepartmentAssocService teamSubdepartmentAssocService;

	public TeamSubdepartmentAssocController(GenericRepository<TeamSubdepartmentAssoc> repository,
			TeamSubdepartmentAssocService teamSubdepartmentAssocService) {
		super(repository);
		this.teamSubdepartmentAssocService = teamSubdepartmentAssocService;
	}

	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createAssociations(
			@RequestBody Object teamSubDepartmentAssocs) {
		return ResponseEntity
				.ok().body(this.teamSubdepartmentAssocService.createTeamSubDepartmentAssociations(teamSubDepartmentAssocs));
	}

	@PostMapping("/getTeams")
	public ResponseEntity<Response> getTeamsBasedOnSubDepartmentRids(@RequestBody Object subDepartmentRids) {
		return ResponseEntity
				.ok().body(this.teamSubdepartmentAssocService.getTeamsBasedOnSubDepartmentRids(subDepartmentRids));
	}

	@PostMapping("/getSubDepartments")
	public ResponseEntity<Response> getSubDepartmentsBasedOnTeamRids(@RequestBody Object teamRids) {
		return ResponseEntity.ok().body(this.teamSubdepartmentAssocService.getSubDepartmentsBasedOnTeamRids(teamRids));
	}

	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteTeamSubDepartmentAssociations(@RequestBody Object teamSubDepartmentAssocRids) {
		return ResponseEntity
				.ok().body(this.teamSubdepartmentAssocService.deleteTeamSubDepartmentAssocs(teamSubDepartmentAssocRids));
	}

}
