//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : SubdepartmentUserRoleAssocController		  //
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

import com.finexcore.fcls.usc.data.entity.SubdepartmentUserRoleAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.SubdepartmentUserRoleAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/subdeptUserrole")
@RestController
public class SubdepartmentUserRoleAssocController extends GenericController<SubdepartmentUserRoleAssoc> {

	private final SubdepartmentUserRoleAssocService subdepartmentUserRoleAssocService;

	public SubdepartmentUserRoleAssocController(GenericRepository<SubdepartmentUserRoleAssoc> repository,
			SubdepartmentUserRoleAssocService subdepartmentUserRoleAssocService) {
		super(repository);
		this.subdepartmentUserRoleAssocService = subdepartmentUserRoleAssocService;
	}

	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createAssociations(
			@RequestBody Object object) {
		return ResponseEntity.ok().body(this.subdepartmentUserRoleAssocService
				.createSubDepartmentUserRoleAssociations(object));
	}

	@PostMapping("/getUserRoles")
	public ResponseEntity<Response> getUserRolesBasedOnSubDepartmentRids(@RequestBody Object object) {
		return ResponseEntity
				.ok().body(this.subdepartmentUserRoleAssocService.getUserRolesBasedOnSubDepartmentRids(object));
	}

	@PostMapping("/getSubDepartments")
	public ResponseEntity<Response> getSubDepartmentsBasedOnUserRoleRids(@RequestBody Object object) {
		return ResponseEntity
				.ok().body(this.subdepartmentUserRoleAssocService.getSubDepartmentsBasedOnUserRoleRids(object));
	}

	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteSubDepartmentUserRoleAssociations(
			@RequestBody Object object) {
		return ResponseEntity.ok().body(this.subdepartmentUserRoleAssocService
				.deleteSubDepartmentUserRoleAssociations(object));
	}

	@PostMapping("/markMain")
	public ResponseEntity<Response> markAsMainUserRole(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.subdepartmentUserRoleAssocService.markAsMainUserRole(object));
	}

//	@PatchMapping("/markBehalf")
//	public ResponseEntity<Response> markAsBehalfOfUserRole(@RequestParam String subDepartmentUserRoleRid,
//			@RequestParam String actType) {
//		return ResponseEntity.ok(this.subdepartmentUserRoleAssocService
//				.markOrUnmarkAsBehalfOfUserRole(subDepartmentUserRoleRid, actType));
//	}

}
