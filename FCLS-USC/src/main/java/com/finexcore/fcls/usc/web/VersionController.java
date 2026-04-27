//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : VersionController							  //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Raudha Ahmed                                //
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.Version;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.VersionService;

@CrossOrigin(origins = "*")
@RequestMapping("/version")
@RestController
public class VersionController extends GenericController<Version> {

	private final VersionService versionService;

	public VersionController(GenericRepository<Version> repository, VersionService versionService) {
		super(repository);
		this.versionService = versionService;
	}

	@PostMapping("/validateVersion")
	public ResponseEntity<Response> validateVersion(@RequestParam String version) {
		return ResponseEntity.ok(this.versionService.validateVersion(version));
	}
	
	@PostMapping("/apiVersion")
	public ResponseEntity<Response> validateVersion() {
		return ResponseEntity.ok(this.versionService.apiVersion());
	}
	
	@PostMapping("/apiDateTime")
	public ResponseEntity<Response> getDateTime() {
		return ResponseEntity.ok(this.versionService.apiDateTime());
	}
}
