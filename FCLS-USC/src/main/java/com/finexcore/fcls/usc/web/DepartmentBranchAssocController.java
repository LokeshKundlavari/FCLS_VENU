//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : DepartmentBranchAssocController	          //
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

import com.finexcore.fcls.usc.data.entity.DepartmentBranchAssoc;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.DepartmentBranchAssocService;

@CrossOrigin(origins = "*")
@RequestMapping("/departmentBranch")
@RestController
public class DepartmentBranchAssocController extends GenericController<DepartmentBranchAssoc> {

	private final DepartmentBranchAssocService departmentBranchAssocService;

	public DepartmentBranchAssocController(GenericRepository<DepartmentBranchAssoc> repository,
			DepartmentBranchAssocService departmentBranchAssocService) {
		super(repository);
		this.departmentBranchAssocService = departmentBranchAssocService;

	}
	
	@PostMapping("/createAssociations")
	public ResponseEntity<Response> create(@RequestBody Object departmentBranchAssocs) {
		return ResponseEntity
				.ok(this.departmentBranchAssocService.createDepartmentBranchAssociation(departmentBranchAssocs));
	}
	
	@PostMapping("/actOrInact")
	public ResponseEntity<Response> actInactTimeRegion(@RequestBody Object departmentBranchAssocReq) {
		return ResponseEntity.ok(this.departmentBranchAssocService
				.activateInactivateDepartmentBranchAssociation(departmentBranchAssocReq));
	}

	@PostMapping("/getBranches")
	public ResponseEntity<Response> getBranchesOnDepartmentRids(@RequestBody Object departmentRids) {
		return ResponseEntity.ok(this.departmentBranchAssocService.getBranchBasedOnDepartmentRids(departmentRids));
	}

	@PostMapping("/getDepartments")
	public ResponseEntity<Response> getDepartmentsBasedOnBranchRids(@RequestBody Object branchRids) {
		return ResponseEntity.ok(this.departmentBranchAssocService.getDepartmentsBasedOnBranchRids(branchRids));
	}


	@PostMapping("/deleteAssociations")
	public ResponseEntity<Response> deleteDepartmentBranchAssociations(@RequestBody Object departmentBranchAssocRids) {
		return ResponseEntity
				.ok(this.departmentBranchAssocService.deleteDepartmentBranchAssociations(departmentBranchAssocRids));
	}

}
