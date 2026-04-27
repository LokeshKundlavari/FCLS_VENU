//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : ApplicationVersionController                //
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

import com.finexcore.fcls.usc.data.entity.ApplicationVersion;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.ApplicationVersionService;

@CrossOrigin(origins = "*")
@RequestMapping("/applicationVersion")
@RestController
public class ApplicationVersionController extends GenericController<ApplicationVersion> {

	private final ApplicationVersionService applicationVersionService;

	public ApplicationVersionController(GenericRepository<ApplicationVersion> repository,
			ApplicationVersionService applicationVersionService) {
		super(repository);
		this.applicationVersionService = applicationVersionService;
	}

	@PostMapping("/create")
	public ResponseEntity<Response> create(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.applicationVersionService.create(object));
	}

	@PostMapping("/get")
	public ResponseEntity<Response> get(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.applicationVersionService.getData(object));
	}
}
