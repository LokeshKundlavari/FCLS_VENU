//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : DepartmentController				          //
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

import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.DepartmentService;

@CrossOrigin(origins = "*")
@RequestMapping("/department")
@RestController
public class DepartmentController extends GenericController<Department> {

	private final DepartmentService departmentService;

	public DepartmentController(GenericRepository<Department> repository, DepartmentService departmentService) {
		super(repository);
		this.departmentService = departmentService;
	}

	@PostMapping("/validateDepartments")
	public ResponseEntity<Response> validateDepartment(@RequestBody Object department) {
		return ResponseEntity.ok().body(this.departmentService.validateDepartment(department));
	}

	@PostMapping("/createDepartments")
	public ResponseEntity<Response> createDepartments(@RequestBody Object department) {
		return ResponseEntity.ok().body(this.departmentService.createDepartment(department));
	}

	@PostMapping("/actOrInact")
	public ResponseEntity<Response> actInactDepartment(@RequestBody Object departmentReq) {
		return ResponseEntity.ok(this.departmentService.activateInactivateDepartment(departmentReq));
	}

	@PostMapping("/getDepartments")
	public ResponseEntity<Response> getDepartmentsBasedOnBankRids(@RequestBody Object bankRids) {
		return ResponseEntity.ok().body(this.departmentService.getAllDepartmentsByBankRid(bankRids));
	}

	@PostMapping("/getAllDepartments")
	public ResponseEntity<Response> getAllDepartments(@RequestBody Object department) {
		return ResponseEntity.ok().body(this.departmentService.getAllDepartments(department));
	}

	@PostMapping("/getDepartmentInquireData")
	public ResponseEntity<Response> getDepartmentInquireData(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.departmentService.getDepartmentInquireData(object));
	}

	@PostMapping("/getFilteredDepartments")
	public ResponseEntity<Response> getFilteredDepartments(@RequestBody Object object) {
		return ResponseEntity.ok(this.departmentService.getFilteredDepartments(object));
	}

	@PostMapping("/initiateUpdateDepartment")
	public ResponseEntity<Response> initiateUpdateDepartment(@RequestBody Object object) {
		return ResponseEntity.ok(this.departmentService.initiateUpdate(object));
	}

	@PostMapping("completeUpdateDepartment")
	public ResponseEntity<Response> completeUpdateDepartment(@RequestBody Object object) {
		return ResponseEntity.ok(this.departmentService.completeUpdate(object));
	}

	@PostMapping("compareDepartmentInquireDTO")
	public ResponseEntity<Response> compareDepartmentInquireDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.departmentService.compareObjects(object));
	}

	@PostMapping("createDepartmentBasedOnDTO")
	public ResponseEntity<Response> createDepartmentBasedOnDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.departmentService.createDepartmentBasedOnDTO(object));
	}

	@PostMapping("/updateBusinessObjectStatus")
	public ResponseEntity<Response> updateBusinessObjectStatus(@RequestBody Object object) {
		return ResponseEntity.ok(this.departmentService.updateBusinessObjectStatus(object));
	}
}
