//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserBranchAssocController					  //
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

import com.finexcore.fcls.usc.data.entity.UserBranchAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.UserBranchAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/userBranch")
@RestController
public class UserBranchAssocController extends GenericController<UserBranchAssoc>{

	private final UserBranchAssocService userBranchAssocService;
	
	public UserBranchAssocController(GenericRepository<UserBranchAssoc> repository, UserBranchAssocService userBranchAssocService) {
		super(repository);
		this.userBranchAssocService = userBranchAssocService;
	}
	
	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createAssociations(
			@RequestBody Object userBranchAssocs) {
		return ResponseEntity
				.ok().body(this.userBranchAssocService.createUserBranchAssociation(userBranchAssocs));
	}
	
	@PostMapping("/getUsers")
	public ResponseEntity<Response> getUserBasedOnBranchRids(@RequestBody Object branchRids) {
		return ResponseEntity.ok().body(this.userBranchAssocService.getUsersByBranchRid(branchRids));
	}

	@PostMapping("/getBranches")
	public ResponseEntity<Response> getBranchesBasedOnUserRids(@RequestBody Object userRids) {
		return ResponseEntity.ok().body(this.userBranchAssocService.getBranchesByUserRid(userRids));
	}
	
	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteUserBranchAssociations(@RequestBody Object userBranchRids) {
		return ResponseEntity.ok().body(this.userBranchAssocService.deleteUserBranchAssociations(userBranchRids));
	}

	@PostMapping("/markMain")
	public ResponseEntity<Response> markAsMainUserBranchAssociation(@RequestBody Object userBranchRid) {
		return ResponseEntity.ok().body(this.userBranchAssocService.markAsUserMainBranch(userBranchRid));
	}

//	@PatchMapping("/markBehalf")
//	public ResponseEntity<Response> markAsBehalfOfUserBranchAssociation(@RequestParam String userBranchRid,
//			@RequestParam String actType) {
//		return ResponseEntity.ok(this.userBranchAssocService.markOrUnmarkAsUserBehalfOfBranch(userBranchRid, actType));
//	}
}
