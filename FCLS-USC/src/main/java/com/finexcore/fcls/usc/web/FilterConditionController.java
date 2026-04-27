//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : FilterConditionController			          //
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

import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.service.FilterConditionService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RequestMapping("/filterCondition")
@RestController
@RequiredArgsConstructor
public class FilterConditionController {

	private final FilterConditionService filterConditionService;

	@PostMapping("/createFilterCondition")
	public ResponseEntity<Response> createFilterCondition(@RequestBody Object object) {
		return ResponseEntity.ok(this.filterConditionService.create(object));
	}

	@PostMapping("/updateFilterCondition")
	public ResponseEntity<Response> updateFilterCondition(@RequestBody Object object) {
		return ResponseEntity.ok(this.filterConditionService.update(object));
	}

	@PostMapping("/deleteFilterCondition")
	public ResponseEntity<Response> deleteFilterCondition(@RequestBody Object object) {
		return ResponseEntity.ok(this.filterConditionService.delete(object));
	}

	@PostMapping("/validateFilterCondition")
	public ResponseEntity<Response> validateFilterCondition(@RequestBody Object object) {
		return ResponseEntity.ok(this.filterConditionService.validate(object, "UI"));
	}

}
