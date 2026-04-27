//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : TeamController					          //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 22 May 2024                                 //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   : (Review on date)                            //
//     Description                      : Controller class where it declares all the  //
//										  available API end-points                    //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.TeamService;

@CrossOrigin(origins = "*")
@RequestMapping("/team")
@RestController
public class TeamController extends GenericController<Team> {

	private final TeamService teamService;

	public TeamController(GenericRepository<Team> repository, TeamService teamService) {
		super(repository);
		this.teamService = teamService;
	}

	@PostMapping("/createTeams")
	public ResponseEntity<Response> createTeams(@RequestBody Object teams) {
		return ResponseEntity.ok().body(this.teamService.createTeam(teams));
	}

	@PatchMapping("/actOrInact")
	public ResponseEntity<Response> activateOrInactivateTeam(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.teamService.activateOrInactivateTeam(object));
	}

	@PostMapping("/getAll")
	public ResponseEntity<Response> getAllTeams(@RequestBody Object filterType) {
		return ResponseEntity.ok().body(this.teamService.getAllTeams(filterType));
	}

	@PostMapping("/fetchTeams")
	public ResponseEntity<Response> fetchTeamsBasedOnDTO(@RequestBody Object fetchDTO) {
		return ResponseEntity.ok().body(this.teamService.fetchTeams(fetchDTO));
	}

	@PostMapping("/getFilteredTeams")
	public ResponseEntity<Response> getFilteredTeams(@RequestBody Object object) {
		return ResponseEntity.ok(this.teamService.getFilteredTeams(object));
	}

	@PostMapping("/getTeamInquireData")
	public ResponseEntity<Response> getTeamInquireData(@RequestBody Object object) {
		return ResponseEntity.ok(this.teamService.getTeamInquireData(object));
	}

	@PostMapping("/initiateUpdateTeam")
	public ResponseEntity<Response> initiateUpdateTeam(@RequestBody Object object) {
		return ResponseEntity.ok(this.teamService.initiateUpdate(object));
	}

	@PostMapping("/validateTeams")
	public ResponseEntity<Response> validateTeams(@RequestBody Object teams) {
		return ResponseEntity.ok(this.teamService.validateTeams(teams));
	}

	@PostMapping("/completeUpdateTeam")
	public ResponseEntity<Response> completeUpdateTeam(@RequestBody Object object) {
		return ResponseEntity.ok(this.teamService.completeUpdate(object));
	}

	@PostMapping("compareTeamInquireDTO")
	public ResponseEntity<Response> compareTeamInquireDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.teamService.compareObjects(object));
	}

	@PostMapping("/updateBusinessObjectStatus")
	public ResponseEntity<Response> updateBusinessObjectStatus(@RequestBody Object object) {
		return ResponseEntity.ok(this.teamService.updateBusinessObjectStatus(object));
	}

}
