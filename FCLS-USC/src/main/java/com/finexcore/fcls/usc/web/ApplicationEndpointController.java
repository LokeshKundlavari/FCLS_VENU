//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : ApplicationEndpointController               //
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.ApplicationEndpoint;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.ApplicationEndpointService;

@CrossOrigin(origins = "*")
@RequestMapping("/endpoints")
@RestController
public class ApplicationEndpointController extends GenericController<ApplicationEndpoint> {

	private final ApplicationEndpointService applicationEndpointService;

	public ApplicationEndpointController(GenericRepository<ApplicationEndpoint> repository,
			ApplicationEndpointService applicationEndpointService) {

		super(repository);
		this.applicationEndpointService = applicationEndpointService;
	}

	@PostMapping("/createEndPoints")
	public ResponseEntity<Response> create(@RequestBody Object applicationEndpoints) {
		return ResponseEntity.ok(applicationEndpointService.createEndPoint(applicationEndpoints));

	}

	@GetMapping("/getAll")
	public ResponseEntity<Response> fetchAllEndPoints() {
		return ResponseEntity.ok(this.applicationEndpointService.getAllEndPoints());
	}

}
