//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : BankController			                  //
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

import com.finexcore.fcls.usc.data.entity.Bank;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.BankService;

@CrossOrigin(origins = "*")
@RequestMapping("/bank")
@RestController
public class BankController extends GenericController<Bank> {

	private final BankService bankService;

	public BankController(GenericRepository<Bank> repository, BankService bankService) {
		super(repository);
		this.bankService = bankService;
	}

	@PostMapping("/validateBank")
	public ResponseEntity<Response> validateBank(@RequestBody Object bank) {
		return ResponseEntity.ok().body(this.bankService.validateBank(bank));
	}

	@PostMapping("/createBanks")
	public ResponseEntity<Response> createBanks(@RequestBody Object bank) {
		return ResponseEntity.ok().body(this.bankService.createBank(bank));
	}

	@GetMapping("/getAll")
	public ResponseEntity<Response> fetchAllBanks() {
		return ResponseEntity.ok(this.bankService.getAllBanks());
	}

	@PostMapping("/getFilteredBanks")
	public ResponseEntity<Response> getFilteredBanks(@RequestBody Object object) {
		return ResponseEntity.ok(this.bankService.getFilteredBanks(object));
	}

	@PostMapping("/initiateUpdateBank")
	public ResponseEntity<Response> initiateUpdateBank(@RequestBody Object object) {
		return ResponseEntity.ok(this.bankService.initiateUpdate(object));
	}

	@PostMapping("/completeUpdateBank")
	public ResponseEntity<Response> completeUpdateBank(@RequestBody Object object) {
		return ResponseEntity.ok(this.bankService.completeUpdate(object));
	}

	@PostMapping("/getBankInquireData")
	public ResponseEntity<Response> getBankInquireData(@RequestBody Object object) {
		return ResponseEntity.ok(this.bankService.getBankInquireData(object));
	}

	@PostMapping("/compareBankInquireDTO")
	public ResponseEntity<Response> compareBankInquireDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.bankService.compareObjects(object));
	}

	@PostMapping("/getMessages")
	public ResponseEntity<Response> getMessages(@RequestBody Object object) {
		return ResponseEntity.ok(this.bankService.getMessages(object));
	}

	@PostMapping("/updateBusinessObjectStatus")
	public ResponseEntity<Response> updateBusinessObjectStatus(@RequestBody Object object) {
		return ResponseEntity.ok(this.bankService.updateBusinessObjectStatus(object));
	}

}
