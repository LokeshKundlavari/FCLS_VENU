//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : LoggingController					          //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Lakshit Sharma                             //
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

import com.finexcore.fcls.usc.data.entity.Logging;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.LoggingService;
@CrossOrigin(origins = "*")
@RequestMapping("/Logging")
@RestController
public class LoggingController extends GenericController<Logging> {
	
	private final LoggingService loggingService;

	public LoggingController(GenericRepository<Logging> repository, LoggingService loggingService) {
		super(repository);
		this.loggingService = loggingService;
	}
	
	@PostMapping("/updateLogLevel")
	public ResponseEntity<Response> updateLogLevel(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.loggingService.updateLogLevel(object));
	}
	
	@PostMapping("/markAsActiveInactive")
	public ResponseEntity<Response> markAsActiveInactive(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.loggingService.markAsActiveInactive(object));
	}
	
	@PostMapping("/getAllLogLevel")
	public ResponseEntity<Response> fetchAllLogLevel(@RequestBody Object object) {
		return ResponseEntity.ok(this.loggingService.getAllLogLevel(object));
	}
	
}
