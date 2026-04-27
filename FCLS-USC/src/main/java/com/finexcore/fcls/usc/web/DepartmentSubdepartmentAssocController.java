//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : DepartmentSubdepartmentAssocController      //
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

import com.finexcore.fcls.usc.data.entity.DepartmentSubdepartmentAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.DepartmentSubdepartmentAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/deptSubdept")
@RestController
public class DepartmentSubdepartmentAssocController extends GenericController<DepartmentSubdepartmentAssoc> {

	private final DepartmentSubdepartmentAssocService departmentSubdepartmentAssocService;

	public DepartmentSubdepartmentAssocController(GenericRepository<DepartmentSubdepartmentAssoc> repository,
			DepartmentSubdepartmentAssocService departmentSubdepartmentAssocService) {
		super(repository);
		this.departmentSubdepartmentAssocService = departmentSubdepartmentAssocService;
	}

	@PostMapping("/createAssociations")
	public ResponseEntity<Response> createDepartmentSubdepartmentAssocs(
			@RequestBody Object departmentSubdepartmentAssoc) {
		return ResponseEntity.ok().body(this.departmentSubdepartmentAssocService
				.createDepartmentSubDepartmentAssociation(departmentSubdepartmentAssoc));
	}

	@PostMapping("/actOrInact")
	public ResponseEntity<Response> actInactDepartment(@RequestBody Object departmentSubdepartmentReq) {
		return ResponseEntity.ok(this.departmentSubdepartmentAssocService
				.activateInactivateDeptSubDeptAssociation(departmentSubdepartmentReq));
	}

	@PostMapping("/getDepartments")
	public ResponseEntity<Response> getDepartmentsBasedOnSubDepartmentRids(@RequestBody Object subDepartmentRids) {
		return ResponseEntity.ok().body(
				this.departmentSubdepartmentAssocService.getDepartmentsBasedOnSubDepartmentRids(subDepartmentRids));
	}

	@PostMapping("/getSubDepartments")
	public ResponseEntity<Response> getSubDepartmentsBasedOnDepartmentRids(@RequestBody Object departmentRids) {
		return ResponseEntity.ok()
				.body(this.departmentSubdepartmentAssocService.getSubDepartmentsBasedOnDepartmentRids(departmentRids));
	}

}
