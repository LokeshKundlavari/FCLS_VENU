//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : SubDepartmentController					  //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.SubDepartment;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.SubDepartmentService;

@CrossOrigin(origins = "*")
@RequestMapping("/subDepartment")
@RestController
public class SubDepartmentController extends GenericController<SubDepartment> {

	private final SubDepartmentService subDepartmentService;

	public SubDepartmentController(GenericRepository<SubDepartment> repository,
			SubDepartmentService subDepartmentService) {
		super(repository);
		this.subDepartmentService = subDepartmentService;
	}

	@PostMapping("/validateSubdepartments")
	public ResponseEntity<Response> validateSubDepartments(@RequestBody Object subDepartment) {
		return ResponseEntity.ok().body(this.subDepartmentService.validateSubDepartment(subDepartment));

	}

	@PostMapping("/createSubdepartments")
	public ResponseEntity<Response> createSubDepartments(@RequestBody Object subDepartment) {
		return ResponseEntity.ok().body(this.subDepartmentService.createSubDepartment(subDepartment));

	}

	@PostMapping("/getAllSubDepartments")
	public ResponseEntity<Response> getAllSubDepartments(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.subDepartmentService.getAllSubDepartments(object));
	}

	@PatchMapping("/actOrInact")
	public ResponseEntity<Response> activateOrInactivateSubdepartment(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.subDepartmentService.activateOrInactivateSubdepartment(object));
	}

	@PostMapping("/getSubdepartmentInquireData")
	public ResponseEntity<Response> getSubdepartmentInquireData(@RequestBody Object object) {
		return ResponseEntity.ok(this.subDepartmentService.getSubdepartmentInquireData(object));
	}

	@PostMapping("/getFilteredSubdepartments")
	public ResponseEntity<Response> getFilteredSubdepartments(@RequestBody Object object) {
		return ResponseEntity.ok(this.subDepartmentService.getFilteredSubdepartments(object));
	}

	@PostMapping("/initiateUpdateSubDepartment")
	public ResponseEntity<Response> initiateUpdateSubDepartment(@RequestBody Object object) {
		return ResponseEntity.ok(this.subDepartmentService.initiateUpdate(object));
	}

	@PostMapping("/completeUpdateSubDepartment")
	public ResponseEntity<Response> completeUpdateSubDepartment(@RequestBody Object object) {
		return ResponseEntity.ok(this.subDepartmentService.completeUpdate(object));
	}

	@PostMapping("compareSubDepartmentInquireDTO")
	public ResponseEntity<Response> compareSubDepartmentInquireDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.subDepartmentService.compareObjects(object));
	}

	@PostMapping("/updateBusinessObjectStatus")
	public ResponseEntity<Response> updateBusinessObjectStatus(@RequestBody Object object) {
		return ResponseEntity.ok(this.subDepartmentService.updateBusinessObjectStatus(object));
	}
	
	@PostMapping("createSubDepartmentBasedOnDTO")
	public ResponseEntity<Response> createSubDepartmentBasedOnDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.subDepartmentService.createSubDepartmentBasedOnDTO(object));
	}
}
