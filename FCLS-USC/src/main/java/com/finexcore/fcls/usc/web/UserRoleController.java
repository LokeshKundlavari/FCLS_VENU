//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserRoleController						  //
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

import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.UserRoleService;

@RestController
@RequestMapping("/userRole")
@CrossOrigin(origins = "*")
public class UserRoleController extends GenericController<UserRole> {

	private final UserRoleService userRoleService;

	public UserRoleController(GenericRepository<UserRole> repository, UserRoleService userRoleService) {
		super(repository);
		this.userRoleService = userRoleService;
	}

	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createRoles(@RequestBody Object userRoles) {
		return ResponseEntity.ok().body(this.userRoleService.createUserRole(userRoles));
	}
	
	@PostMapping("/validate")
	public ResponseEntity<Response> validateUserRoles(@RequestBody Object object) {
		return ResponseEntity.ok(this.userRoleService.validateUserRoles(object));
	}

	@PostMapping("/fetch")
	public ResponseEntity<Response> getUserRoles(@RequestBody Object filterType) {
		return ResponseEntity.ok().body(this.userRoleService.getAllUserRoles(filterType));
	}

	@PostMapping("/actOrInact")
	public ResponseEntity<Response> activateOrInactivate(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.userRoleService.activateOrInactivate(object));
	}

	@PostMapping("/getFilteredUserRoles")
	public ResponseEntity<Response> getFilteredUserRoles(@RequestBody Object object) {
		return ResponseEntity.ok(this.userRoleService.getFilteredUserRoles(object));
	}

	@PostMapping("/initiateUpdateUserRole")
	public ResponseEntity<Response> initiateUpdateUserRole(@RequestBody Object object) {
		return ResponseEntity.ok(this.userRoleService.initiateUpdate(object));
	}

	@PostMapping("/completeUpdateUserRole")
	public ResponseEntity<Response> completeUpdateUserRole(@RequestBody Object object) {
		return ResponseEntity.ok(this.userRoleService.completeUpdate(object));
	}

	@PostMapping("compareUserRoleInquireDTO")
	public ResponseEntity<Response> compareUserRoleInquireDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.userRoleService.compareObjects(object));
	}

	@PostMapping("/getUserRoleInquireData")
	public ResponseEntity<Response> getUserRoleInquireData(@RequestBody Object object) {
		return ResponseEntity.ok(this.userRoleService.getUserRoleInquireData(object));
	}
	
	@PostMapping("/updateBusinessObjectStatus")
	public ResponseEntity<Response> updateBusinessObjectStatus(@RequestBody Object object) {
		return ResponseEntity.ok(this.userRoleService.updateBusinessObjectStatus(object));
	}

}
