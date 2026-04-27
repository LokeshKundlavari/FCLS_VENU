//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : RuleDefinitionController			          //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 22 May 2024                                 //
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

import com.finexcore.fcls.usc.data.entity.RuleDefinition;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.RuleDefinitionService;
import com.finexcore.fcls.usc.service.RuleEngineService;

@RestController
@RequestMapping("/ruleEngine")
@CrossOrigin(origins = "*")
public class RuleDefinitionController extends GenericController<RuleDefinition> {

	private final RuleDefinitionService ruleDefinitionService;
	private final RuleEngineService ruleEngineService;

	public RuleDefinitionController(GenericRepository<RuleDefinition> repository,
			RuleDefinitionService ruleDefinitionService, RuleEngineService ruleEngineService) {
		super(repository);
		this.ruleDefinitionService = ruleDefinitionService;
		this.ruleEngineService = ruleEngineService;
	}

	@PostMapping("/createRule")
	public ResponseEntity<Response> createRule(@RequestBody Object object) {
		return ResponseEntity.ok(this.ruleDefinitionService.createRule(object));
	}

	@PostMapping("/getRuleInquireData")
	public ResponseEntity<Response> getRuleInquireData(@RequestBody Object object) {
		return ResponseEntity.ok(this.ruleDefinitionService.getRuleInquireData(object));
	}

	@PostMapping("/callRuleEngine")
	public ResponseEntity<Response> callRuleEngine(@RequestBody Object object) {
		return ResponseEntity.ok(this.ruleEngineService.callRuleEngine(object));
	}

	@PostMapping("/getFilteredRuleDefinitions")
	public ResponseEntity<Response> getFilteredRuleDefinitions(@RequestBody Object object) {
		return ResponseEntity.ok(this.ruleDefinitionService.getFilteredRuleDefinitions(object));
	}

	@PostMapping("/updateBusinessObjectStatus")
	public ResponseEntity<Response> updateBusinessObjectStatus(@RequestBody Object object) {
		return ResponseEntity.ok(this.ruleDefinitionService.updateBusinessObjectStatus(object));
	}

	@PostMapping("/initiateUpdateRule")
	public ResponseEntity<Response> initiateUpdateRule(@RequestBody Object object) {
		return ResponseEntity.ok(this.ruleDefinitionService.initiateUpdate(object));
	}

	@PostMapping("/completeUpdateRule")
	public ResponseEntity<Response> completeUpdateRule(@RequestBody Object object) {
		return ResponseEntity.ok(this.ruleDefinitionService.completeUpdate(object));
	}

	@PostMapping("compareRuleInquireDTO")
	public ResponseEntity<Response> compareRuleInquireDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.ruleDefinitionService.compareObjects(object));
	}
	
	@PostMapping("/validate")
	public ResponseEntity<Response> validate(@RequestBody Object object) {
		return ResponseEntity.ok(this.ruleDefinitionService.validate(object));
	}
	
	@PostMapping("/retrieveEventOutputTypes")
	public ResponseEntity<Response> retrieveEventOutputTypes(@RequestBody Object object) {
		return ResponseEntity.ok(this.ruleEngineService.retrieveEventOutputTypes(object));
	}
}
