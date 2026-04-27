//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UsersUserRoleAssocController				  //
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

import com.finexcore.fcls.usc.data.entity.UsersUserRoleAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.UsersUserRoleAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/usersUserrole")
@RestController
public class UsersUserRoleAssocController extends GenericController<UsersUserRoleAssoc> {

	private final UsersUserRoleAssocService usersUserRoleService;

	public UsersUserRoleAssocController(GenericRepository<UsersUserRoleAssoc> repository,
			UsersUserRoleAssocService usersUserRoleService) {
		super(repository);
		this.usersUserRoleService = usersUserRoleService;
	}

	@PostMapping("/getUserRoles")
	public ResponseEntity<Response> getUserRolesBasedOnUserRids(@RequestBody Object userRids) {
		return ResponseEntity.ok(this.usersUserRoleService.getAllUserRolesofUsers(userRids));
	}

	@PostMapping("/getUsers")
	public ResponseEntity<Response> getUsersBasedOnUserRoleRids(@RequestBody Object userRoleRids) {
		return ResponseEntity.ok(this.usersUserRoleService.getAllUsersOfUserRoles(userRoleRids));
	}

	@PostMapping("/createAssociations")
	public ResponseEntity<Response> create(@RequestBody Object usersUserRoles) {
		return ResponseEntity.ok(this.usersUserRoleService.createUsersUserRole(usersUserRoles));
	}

	@PostMapping("/markMain")
	public ResponseEntity<Response> markAsMain(@RequestBody Object usersUserRoleRid) {
		return ResponseEntity.ok(this.usersUserRoleService.markAsMainUserRole(usersUserRoleRid));
	}

//	@PutMapping("/markSecond")
//	public ResponseEntity<Response> markAsSecond(@RequestParam String usersUserRoleRid, @RequestParam String actType) {
//		return ResponseEntity.ok(this.usersUserRoleService.markAsSecondUserRole(usersUserRoleRid, actType));
//	}

	@PostMapping("/fetchUserRoles")
	public ResponseEntity<Response> fetchUserRoles(@RequestBody Object dto) {
		return ResponseEntity.ok(this.usersUserRoleService.getUserRolesBasedOnDTO(dto));
	}
	
	@PostMapping("/getUserRolesOfUser")
	public ResponseEntity<Response> getUserRolesOfUser(@RequestBody Object object) {
		return ResponseEntity.ok(this.usersUserRoleService.getUserRolesOfUser(object));
	}
	
}
