//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserSubdepartmentAssocController			  //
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

import com.finexcore.fcls.usc.data.entity.UserSubdepartmentAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.UserSubdepartmentAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/userSubdepartment")
@RestController
public class UserSubdepartmentAssocController extends GenericController<UserSubdepartmentAssoc> {

	private final UserSubdepartmentAssocService userSubdepartmentAssocService;

	public UserSubdepartmentAssocController(GenericRepository<UserSubdepartmentAssoc> repository,
			UserSubdepartmentAssocService userSubdepartmentAssocService) {
		super(repository);
		this.userSubdepartmentAssocService = userSubdepartmentAssocService;
	}

	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createAssociations(
			@RequestBody Object userSubdepartmentAssocs) {
		return ResponseEntity
				.ok().body(this.userSubdepartmentAssocService.createUserSubdepartmentAssociations(userSubdepartmentAssocs));
	}

	@PostMapping("/getUsers")
	public ResponseEntity<Response> getUserBasedOnSubdepartmentRids(@RequestBody Object subDepartmentRids) {
		return ResponseEntity
				.ok().body(this.userSubdepartmentAssocService.getUsersBasedOnSubdepartmentRids(subDepartmentRids));
	}

	@PostMapping("/getSubDepartments")
	public ResponseEntity<Response> getSubdepartmentsBasedOnUserRids(@RequestBody Object userRids) {
		return ResponseEntity.ok().body(this.userSubdepartmentAssocService.getSubdepartmentsBasedOnUserRids(userRids));
	}

	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteUserSubDepartmentAssociations(@RequestBody Object userSubDepartmentRids) {
		return ResponseEntity
				.ok().body(this.userSubdepartmentAssocService.deleteUserSubdepartmentAssociations(userSubDepartmentRids));
	}

	@PostMapping("/markMain")
	public ResponseEntity<Response> markAsMainUserSubDepartmentAssociation(@RequestBody Object userSubDepartmentRid) {
		return ResponseEntity.ok().body(this.userSubdepartmentAssocService.markAsUserMainSubdepartment(userSubDepartmentRid));
	}

//	@PatchMapping("/markBehalf")
//	public ResponseEntity<Response> markAsBehalfOfUserSubDepartmentAssociation(@RequestParam String userSubDepartmentRid,
//			@RequestParam String actType) {
//		return ResponseEntity.ok(this.userSubdepartmentAssocService
//				.markOrUnmarkAsUserBehalfOfSubdepartment(userSubDepartmentRid, actType));
//	}

}
