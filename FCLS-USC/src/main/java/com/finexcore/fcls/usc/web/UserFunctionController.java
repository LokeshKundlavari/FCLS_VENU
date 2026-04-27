//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserFunctionController					  //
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.UserFunction;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.UserFunctionService;

@RestController
@RequestMapping("/userFunction")
@CrossOrigin(origins = "*")
public class UserFunctionController extends GenericController<UserFunction> {

	private final UserFunctionService userFunctionService;

	public UserFunctionController(GenericRepository<UserFunction> repository, UserFunctionService userFunctionService) {
		super(repository);
		this.userFunctionService = userFunctionService;
	}

	@PostMapping("/createUserFunction")
	public ResponseEntity<Response> create(@RequestBody Object userFunctions) {
		return ResponseEntity.ok().body(this.userFunctionService.createUserFunction(userFunctions));
	}

	@GetMapping("/getUserFunctionData")
	public ResponseEntity<Object> getUserFunctionData() {
		return ResponseEntity.ok(this.userFunctionService.getUserFunctionData());
	}

	@GetMapping("/generateUserFunctionMasterTemplate")
	public ResponseEntity<Object> generateMasterTemplate() {
		return ResponseEntity.ok(this.userFunctionService.generateUserFunctionMasterTemplate());
	}

}
