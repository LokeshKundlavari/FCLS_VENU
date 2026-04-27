//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : BranchUserRoleAssocController		         //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 18Dec2023                                   //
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

import com.finexcore.fcls.usc.data.entity.BranchUserRoleAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.BranchUserRoleAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/branchUserrole")
@RestController
public class BranchUserRoleAssocController extends GenericController<BranchUserRoleAssoc> {

	private final BranchUserRoleAssocService branchUserRoleAssocService;
	
	public BranchUserRoleAssocController(GenericRepository<BranchUserRoleAssoc> repository, BranchUserRoleAssocService branchUserRoleAssocService) {
		super(repository);
		this.branchUserRoleAssocService = branchUserRoleAssocService;
	}
	
	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createAssociations(
			@RequestBody Object branchUserRoleAssocs) {
		return ResponseEntity
				.ok(this.branchUserRoleAssocService.createBranchUserRoleAssociation(branchUserRoleAssocs));
	}
	
	@PostMapping("/getUsers")
	public ResponseEntity<Response> getUserBasedOnBranchRids(@RequestBody Object branchRids) {
		return ResponseEntity.ok(this.branchUserRoleAssocService.getAllUserRolesByBranch(branchRids));
	}

	@PostMapping("/getBranches")
	public ResponseEntity<Response> getBranchesBasedOnUserRids(@RequestBody Object userRids) {
		return ResponseEntity.ok(this.branchUserRoleAssocService.getAllBranchesOfUserRole(userRids));
	}
	
	@PostMapping("/markMain")
	public ResponseEntity<Response> markAsMainUserRole(@RequestBody Object userBranchRid) {
		return ResponseEntity.ok(this.branchUserRoleAssocService.markAsMainUserRole(userBranchRid));
	}
	
//	@PatchMapping("/markAsSecondRole")
//	public ResponseEntity<Response> markAsSecondUserRole(@RequestParam String branchUserRoleAssociationRid, @RequestParam String actType) {
//		return ResponseEntity.ok(this.branchUserRoleAssocService.markAsSecondUserRole(branchUserRoleAssociationRid, actType));
//	}
}
