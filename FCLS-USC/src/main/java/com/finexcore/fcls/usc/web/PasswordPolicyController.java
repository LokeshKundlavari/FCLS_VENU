//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : PasswordPolicyController			          //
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

import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.service.PasswordPolicyService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RequestMapping("/passwordPolicy")
@RestController
@RequiredArgsConstructor
public class PasswordPolicyController {

	private final PasswordPolicyService passwordPolicyService;

	@PostMapping("/create")
	public ResponseEntity<Response> createPasswordPolicy(@RequestBody Object passwordPolicy) {
		return ResponseEntity.ok(this.passwordPolicyService.createPasswordPolicy(passwordPolicy));
	}

	@GetMapping("/fetchActive")
	public ResponseEntity<Response> getActivePasswordPolicy() {
		return ResponseEntity.ok(this.passwordPolicyService.fetchActivePasswordPolicy());
	}

	@PostMapping("/actOrInact")
	public ResponseEntity<Response> activateOrInactivate(@RequestBody Object passwordPolicyReq) {
		return ResponseEntity.ok(this.passwordPolicyService.activateOrInactivatePasswordPolicy(passwordPolicyReq));
	}

	@PostMapping("/createGeneralSetting")
	public ResponseEntity<Response> createGeneralSetting(@RequestBody Object object) {
		return ResponseEntity.ok(this.passwordPolicyService.createGeneralSetting(object));
	}

	@PostMapping("/getGeneralSettingEnquireData")
	public ResponseEntity<Response> getGeneralSettingEnquireData(@RequestBody Object object) {
		return ResponseEntity.ok(this.passwordPolicyService.getGeneralSettingEnquireData(object));
	}

	@PostMapping("/initiateUpdateGeneralSetting")
	public ResponseEntity<Response> initiateUpdateGeneralSetting(@RequestBody Object object) {
		return ResponseEntity.ok(this.passwordPolicyService.initiateUpdate(object));
	}

	@PostMapping("/completeUpdateGeneralSetting")
	public ResponseEntity<Response> completeUpdateGeneralSetting(@RequestBody Object object) {
		return ResponseEntity.ok(this.passwordPolicyService.completeUpdate(object));
	}

	@PostMapping("compareGeneralSettingEnquireDTO")
	public ResponseEntity<Response> compareGeneralSettingEnquireDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.passwordPolicyService.compareObjects(object));
	}

}
