//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserTableFilterController					  //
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

import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.service.UserTableFilterService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RequestMapping("/userTableFilter")
@RestController
@RequiredArgsConstructor
public class UserTableFilterController {

	private final UserTableFilterService userTableFilterService;

	@PostMapping("/createUserFilter")
	public ResponseEntity<Response> createUserFilter(@RequestBody Object object) {
		return ResponseEntity.ok(this.userTableFilterService.create(object));
	}

	@PostMapping("/actOrFavFilter")
	public ResponseEntity<Response> actOrFavFilter(@RequestBody Object object) {
		return ResponseEntity.ok(this.userTableFilterService.actOrFavFilter(object));
	}

	@PostMapping("/markAsDefaultFilter")
	public ResponseEntity<Response> markAsDefaultFilter(@RequestBody Object object) {
		return ResponseEntity.ok(this.userTableFilterService.markAsDefaultFilter(object));
	}

	@PostMapping("/validate")
	public ResponseEntity<Response> validate(@RequestBody Object object) {
		return ResponseEntity.ok(this.userTableFilterService.validate(object, "UI"));
	}

	@PostMapping("/updateUserFilter")
	public ResponseEntity<Response> updateUserFilter(@RequestBody Object object) {
		return ResponseEntity.ok(this.userTableFilterService.update(object));
	}

	@PostMapping("/deleteUserFilter")
	public ResponseEntity<Response> deleteUserFilter(@RequestBody Object object) {
		return ResponseEntity.ok(this.userTableFilterService.delete(object));
	}

	@PostMapping("/getFiltersOfUser")
	public ResponseEntity<Response> getFiltersOfUser(@RequestBody Object object) {
		return ResponseEntity.ok(this.userTableFilterService.getFiltersOfUser(object));
	}

	@PostMapping("/getUserFilter")
	public ResponseEntity<Response> getUserFilters(@RequestBody Object object) {
		return ResponseEntity.ok(this.userTableFilterService.getData(object));
	}
	
	@PostMapping("/createFilterBasedOnDTO")
	public ResponseEntity<Response> createFilterBasedOnDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.userTableFilterService.createFilterBasedOnDTO(object));
	}

	@PostMapping("/updateFilterBasedOnDTO")
	public ResponseEntity<Response> updateFilterBasedOnDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.userTableFilterService.updateFilterBasedOnDTO(object));
	}

}
