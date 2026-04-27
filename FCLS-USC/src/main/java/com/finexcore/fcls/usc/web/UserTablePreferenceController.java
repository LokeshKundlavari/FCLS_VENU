//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserTablePreferenceController				  //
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
import com.finexcore.fcls.usc.service.UserTablePreferenceService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/userTablePreference")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class UserTablePreferenceController {

	private final UserTablePreferenceService userTablePreferenceService;

	@PostMapping("/createUserTablePreference")
	public ResponseEntity<Response> createUserTablePreference(@RequestBody Object object) {
		return ResponseEntity.ok(this.userTablePreferenceService.create(object));
	}

}
