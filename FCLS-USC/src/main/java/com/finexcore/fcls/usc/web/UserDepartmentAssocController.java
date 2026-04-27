//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserDepartmentAssocController				  //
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

import com.finexcore.fcls.usc.data.entity.UserDepartmentAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.UserDepartmentAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/userDepartment")
@RestController
public class UserDepartmentAssocController extends GenericController<UserDepartmentAssoc> {

	private final UserDepartmentAssocService userDepartmentAssocService;

	public UserDepartmentAssocController(GenericRepository<UserDepartmentAssoc> repository,
			UserDepartmentAssocService userDepartmentAssocService) {
		super(repository);
		this.userDepartmentAssocService = userDepartmentAssocService;
	}

	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createAssociations(
			@RequestBody Object userDepartmentAssocs) {
		return ResponseEntity
				.ok().body(this.userDepartmentAssocService.createUserDepartmentAssociations(userDepartmentAssocs));
	}

	@PostMapping("/getUsers")
	public ResponseEntity<Response> getUserBasedOnDepartmentRids(@RequestBody Object departmentRids) {
		return ResponseEntity.ok().body(this.userDepartmentAssocService.getUsersBasedOnDepartmentRids(departmentRids));
	}

	@PostMapping("/getDepartments")
	public ResponseEntity<Response> getDepartmentsBasedOnUserRids(@RequestBody Object userRids) {
		return ResponseEntity.ok().body(this.userDepartmentAssocService.getDepartmentsBasedOnUserRids(userRids));
	}

	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteUserDepartmentAssociations(@RequestBody Object userDepartmentRids) {
		return ResponseEntity.ok().body(this.userDepartmentAssocService.deleteUserDepartmentAssociations(userDepartmentRids));
	}

	@PostMapping("/markMain")
	public ResponseEntity<Response> markAsMainUserDepartmentAssociation(@RequestBody Object userDepartmentRid) {
		return ResponseEntity.ok().body(this.userDepartmentAssocService.markAsUserMainDepartment(userDepartmentRid));
	}

//	@PatchMapping("/markBehalf")
//	public ResponseEntity<Response> markAsBehalfOfUserDepartmentAssociation(@RequestParam String userDepartmentRid,
//			@RequestParam String actType) {
//		return ResponseEntity
//				.ok(this.userDepartmentAssocService.markOrUnmarkAsUserBehalfOfDepartment(userDepartmentRid, actType));
//	}

}
