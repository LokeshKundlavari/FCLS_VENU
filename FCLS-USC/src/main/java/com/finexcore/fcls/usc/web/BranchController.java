//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : BranchController					          //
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

import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.BranchService;

@CrossOrigin(origins = "*")
@RequestMapping("/branch")
@RestController
public class BranchController extends GenericController<Branch> {

	private final BranchService branchService;

	public BranchController(GenericRepository<Branch> repository, BranchService branchService) {
		super(repository);
		this.branchService = branchService;
	}

	@PostMapping("/validateBranch")
	public ResponseEntity<Response> validateBranch(@RequestBody Object branch) {
		return ResponseEntity.ok().body(this.branchService.validateBranch(branch));
	}

	@PostMapping("/createBranches")
	public ResponseEntity<Response> createBranches(@RequestBody Object branch) {
		return ResponseEntity.ok().body(this.branchService.createBranch(branch));
	}

	@PostMapping("/activateOrInactivateBranch")
	public ResponseEntity<Response> activateOrInactivateBranch(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.branchService.activateOrInactivateBranch(object));
	}

	@PostMapping("/getBranchesBasedOnTimeRegionRids")
	public ResponseEntity<Response> getBranchesBasedOnTimeRegionRids(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.branchService.getBranchesBasedOnTimeRegions(object));
	}

	@PostMapping("/getAllBranches")
	public ResponseEntity<Response> getAllBranches(@RequestBody Object filterType) {
		return ResponseEntity.ok().body(this.branchService.getAllBranches(filterType));
	}

	@PostMapping("/getBranchesBasedOnBank")
	public ResponseEntity<Response> getBranchesBasedOnBank(@RequestBody Object bankRids) {
		return ResponseEntity.ok().body(this.branchService.getBranchesBasedOnBank(bankRids));
	}

	@PostMapping("/getFilteredBranches")
	public ResponseEntity<Response> getFilteredBranches(@RequestBody Object object) {
		return ResponseEntity.ok(this.branchService.getFilteredBranches(object));
	}

	@PostMapping("/initiateUpdateBranch")
	public ResponseEntity<Response> initiateUpdateBranch(@RequestBody Object object) {
		return ResponseEntity.ok(this.branchService.initiateUpdate(object));
	}

	@PostMapping("/getBranchInquireData")
	public ResponseEntity<Response> getBranchInquireData(@RequestBody Object object) {
		return ResponseEntity.ok(this.branchService.getBranchInquireData(object));
	}

	@PostMapping("completeUpdateBranch")
	public ResponseEntity<Response> completeUpdateBranch(@RequestBody Object object) {
		return ResponseEntity.ok(this.branchService.completeUpdate(object));
	}

	@PostMapping("compareBranchInquireDTO")
	public ResponseEntity<Response> compareBranchInquireDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.branchService.compareObjects(object));
	}

	@PostMapping("/updateBusinessObjectStatus")
	public ResponseEntity<Response> updateBusinessObjectStatus(@RequestBody Object object) {
		return ResponseEntity.ok(this.branchService.updateBusinessObjectStatus(object));
	}

}
