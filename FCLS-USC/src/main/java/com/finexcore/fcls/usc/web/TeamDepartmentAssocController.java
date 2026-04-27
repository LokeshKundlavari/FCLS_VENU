//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : TeamDepartmentAssocController				  //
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

import com.finexcore.fcls.usc.data.entity.TeamDepartmentAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.TeamDepartmentAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/teamDepartment")
@RestController
public class TeamDepartmentAssocController extends GenericController<TeamDepartmentAssoc> {

	private final TeamDepartmentAssocService teamDepartmentAssocService;

	public TeamDepartmentAssocController(GenericRepository<TeamDepartmentAssoc> repository,
			TeamDepartmentAssocService teamDepartmentAssocService) {
		super(repository);
		this.teamDepartmentAssocService = teamDepartmentAssocService;
	}

	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createAssociations(
			@RequestBody Object teamDepartmentAssocs) {
		return ResponseEntity
				.ok().body(this.teamDepartmentAssocService.createTeamDepartmentAssociations(teamDepartmentAssocs));
	}

	@PostMapping("/getTeams")
	public ResponseEntity<Response> getTeamsBasedOnDepartmentRids(@RequestBody Object departmentRids) {
		return ResponseEntity.ok().body(this.teamDepartmentAssocService.getTeamsBasedOnDepartmentRids(departmentRids));
	}

	@PostMapping("/getDepartments")
	public ResponseEntity<Response> getDepartmentsBasedOnTeamRids(@RequestBody Object teamRids) {
		return ResponseEntity.ok().body(this.teamDepartmentAssocService.getDepartmentsBasedOnTeamRids(teamRids));
	}

	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteTeamDepartmentAssociations(@RequestBody Object teamDepartmentAssocRids) {
		return ResponseEntity
				.ok().body(this.teamDepartmentAssocService.deleteTeamDepartmentAssocRids(teamDepartmentAssocRids));
	}

}
