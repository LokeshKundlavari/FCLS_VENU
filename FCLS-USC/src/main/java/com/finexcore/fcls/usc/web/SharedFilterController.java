//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : SharedFilterController					  //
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
import com.finexcore.fcls.usc.service.SharedFilterService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RequestMapping("/sharedFilter")
@RestController
@RequiredArgsConstructor
public class SharedFilterController {

	private final SharedFilterService sharedFilterService;

	@PostMapping("/createSharedFilter")
	public ResponseEntity<Response> createSharedFilter(@RequestBody Object object) {
		return ResponseEntity.ok(this.sharedFilterService.create(object));
	}

	@PostMapping("/deleteSharedFilter")
	public ResponseEntity<Response> deleteSharedFilter(@RequestBody Object object) {
		return ResponseEntity.ok(this.sharedFilterService.delete(object));
	}

	@PostMapping("/validateSharedFilter")
	public ResponseEntity<Response> validateSharedFilter(@RequestBody Object object) {
		return ResponseEntity.ok(this.sharedFilterService.validate(object, "UI"));
	}

}
