//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : DepartmentUserRoleAssocController	          //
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

import com.finexcore.fcls.usc.data.entity.DepartmentUserRoleAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.DepartmentUserRoleAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/departmentUserrole")
@RestController
public class DepartmentUserRoleAssocController extends GenericController<DepartmentUserRoleAssoc> {

	private final DepartmentUserRoleAssocService departmentUserRoleAssocService;

	public DepartmentUserRoleAssocController(GenericRepository<DepartmentUserRoleAssoc> repository,
			DepartmentUserRoleAssocService departmentUserRoleAssocService) {
		super(repository);
		this.departmentUserRoleAssocService = departmentUserRoleAssocService;
	}

	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createAssociations(
			@RequestBody Object departmentUserRoleAssocs) {
		return ResponseEntity
				.ok(this.departmentUserRoleAssocService.createDepartmentUserRoleAssociations(departmentUserRoleAssocs));
	}

	@PostMapping("/getUserRoles")
	public ResponseEntity<Response> getUserRolesBasedOnDepartmentRids(@RequestBody Object departmentRids) {
		return ResponseEntity.ok(this.departmentUserRoleAssocService.getUserRolesBasedOnDepartmentRids(departmentRids));
	}

	@PostMapping("/getDepartments")
	public ResponseEntity<Response> getDepartmentsBasedOnUserRoleRids(@RequestBody Object userRoleRids) {
		return ResponseEntity.ok(this.departmentUserRoleAssocService.getDepartmentsBasedOnUserRoleRids(userRoleRids));
	}

	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteUserRoleDepartmentAssociations(@RequestBody Object departmentUserRoleRids) {
		return ResponseEntity
				.ok(this.departmentUserRoleAssocService.deleteDepartmentUserRoleAssociations(departmentUserRoleRids));
	}

	@PostMapping("/markMain")
	public ResponseEntity<Response> markAsMainUserRole(@RequestBody Object departmentUserRoleRid) {
		return ResponseEntity.ok(this.departmentUserRoleAssocService.markAsMainUserRole(departmentUserRoleRid));
	}

//	@PatchMapping("/markSecond")
//	public ResponseEntity<Response> markAsBehalfOfUserRole(@RequestParam String departmentUserRoleRid,
//			@RequestParam String actType) {
//		return ResponseEntity
//				.ok(this.departmentUserRoleAssocService.markOrUnmarkAsSecondUserRole(departmentUserRoleRid, actType));
//	}

}
