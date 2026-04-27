//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : GlobalParameterController			          //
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.GlobalParameter;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.GlobalParameterService;

@CrossOrigin(origins = "*")
@RequestMapping("/globalParamter")
@RestController
public class GlobalParameterController extends GenericController<GlobalParameter> {

	private final GlobalParameterService globalParameterService;

	public GlobalParameterController(GenericRepository<GlobalParameter> repository,
			GlobalParameterService globalParameterService) {
		super(repository);
		this.globalParameterService = globalParameterService;
	}

	@PostMapping("/createGlobalParameters")
	public ResponseEntity<Response> createGlobalParameters(@RequestBody Object object) {
		return ResponseEntity.ok(this.globalParameterService.createGlobalParameters(object));

	}

	@PostMapping("/getGlobalParametersInquireData")
	public ResponseEntity<Response> getGlobalParametersInquireData(@RequestBody Object object) {
		return ResponseEntity.ok(this.globalParameterService.getGlobalParametersInquireData(object));

	}

	@PostMapping("/getGlobalValuesInquireData")
	public ResponseEntity<Response> getGlobalValuesInquireData(@RequestBody Object object) {
		return ResponseEntity.ok(this.globalParameterService.getGlobalValuesInquireData(object));

	}

	@PostMapping("/initiateUpdate")
	public ResponseEntity<Response> initiateUpdate(@RequestBody Object object) {
		return ResponseEntity.ok(this.globalParameterService.initiateUpdate(object));

	}

	@PostMapping("/completeUpdate")
	public ResponseEntity<Response> completeUpdate(@RequestBody Object object) {
		return ResponseEntity.ok(this.globalParameterService.completeUpdate(object));

	}

	@PostMapping("/comapreObjects")
	public ResponseEntity<Response> comapreObjects(@RequestBody Object object) {
		return ResponseEntity.ok(this.globalParameterService.comapreObjects(object));

	}

	@GetMapping("/extractGlobalParameter")
	public ResponseEntity<String> extractGlobalParameter(@RequestParam String parameterCode,
			@RequestParam String moduleRid, @RequestParam(required = false) String branchRid) {
		return ResponseEntity
				.ok(this.globalParameterService.extractGlobalParameter(parameterCode, moduleRid, branchRid));

	}

	@PostMapping("/getFilteredGlobalParameters")
	public ResponseEntity<Response> getFilteredGlobalParameters(@RequestBody Object object) {
		return ResponseEntity.ok(this.globalParameterService.getFilteredGlobalParameters(object));
	}

}
