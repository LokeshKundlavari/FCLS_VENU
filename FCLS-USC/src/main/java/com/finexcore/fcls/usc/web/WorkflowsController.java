//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : WorkflowsController.java                    //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Charm Bautista                              //
//     Written on                       : NA                                          //
//     Code Review by                   : NA                                          //
//     Code Review on                   : 16Dec2023                                   //
//     Description                      : Controller class where it declares all the  //
//										  available API end-points                    //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.web;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;
import com.finexcore.fcls.usc.data.entity.Workflows;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.WorkflowsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@CrossOrigin(origins = "*")
@RequestMapping("/workflow")
@RestController
@Tag(name = "Workflow APIs", description = "Available endpoints in this controller for testing and documentation")
public class WorkflowsController extends GenericController<Workflows> {

	private final WorkflowsService service;

	public WorkflowsController(GenericRepository<Workflows> repository, WorkflowsService service) {
		super(repository);
		this.service = service;
	}

	@PostMapping(value = "/getData", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Get the data based on parameter pass inside the request", description = "Provides the data with status based on the result of the process", responses = {
			@ApiResponse(content = @Content(schema = @Schema(implementation = Response.class))) })
	public ResponseEntity<Response> getData(@RequestBody Object request) {
		return ResponseEntity.ok(service.getData(request));
	}

	@PostMapping(value = "/create", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Insert new data with validation", description = "Provides the data with status based on the result of the process", responses = {
			@ApiResponse(content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Response.class))) })
	public ResponseEntity<Response> createData(@RequestBody Object request) {
		return ResponseEntity.ok(service.create(request));
	}

	@PatchMapping(value = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Update data with validation", description = "Provides the data with status based on the result of the process", responses = {
			@ApiResponse(content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Response.class))) })
	public ResponseEntity<Response> updateData(@RequestBody Object request) {
		return ResponseEntity.ok(service.update(request));
	}

	@DeleteMapping(value = "/delete", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Delete data with validation", description = "Provides the data with status based on the result of the process", responses = {
			@ApiResponse(content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Response.class))) })
	public ResponseEntity<Response> deleteData(@RequestBody Object request) {
		return ResponseEntity.ok(service.delete(request));
	}

	@PostMapping(value = "/validate", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Validate the data based on parameter pass inside the request", description = "Provides the data with status based on the result of the process", responses = {
			@ApiResponse(content = @Content(schema = @Schema(implementation = Response.class))) })
	public ResponseEntity<Response> validateData(@RequestBody Object request, String httpMethod) {
		return ResponseEntity.ok(service.validate(request, httpMethod));
	}

	@PostMapping(value = "/dataGroups", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Fetch the group data - Modules, SubModules, Events from workflow based on parameter pass inside the request", description = "Provides the data with status based on the result of the process", responses = {
			@ApiResponse(content = @Content(schema = @Schema(implementation = Response.class))) })
	public ResponseEntity<Response> dataGroupings(@RequestBody Object request) {
		return service.workflowDataGroupings(request);
	}

	@PostMapping(value = "/action", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Approve or Reject Workflow Action based on parameter pass inside the request", description = "Provides the data with status based on the result of the process", responses = {
			@ApiResponse(content = @Content(schema = @Schema(implementation = Response.class))) })
	public ResponseEntity<Response> workflowAction(@RequestBody Object request) {
		return service.workflowAction(request);
	}

	@PostMapping(value = "/stage", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Get the workflow stage or current workflow steps details", description = "Provides the data with status based on the result of the process", responses = {
			@ApiResponse(content = @Content(schema = @Schema(implementation = Response.class))) })
	public ResponseEntity<Response> workflowStage(@RequestBody Object request) {
		return ResponseEntity.ok(service.workflowStage(request));
	}

	@PostMapping("/getFilteredWorkflows")
	public ResponseEntity<Response> getFilteredWorkflows(@RequestBody Object object) {
		return ResponseEntity.ok(this.service.getFilteredWorkflows(object));
	}

	@PostMapping("/getWorkflowInquireData")
	public ResponseEntity<Response> getWorkflowInquireData(@RequestBody Object object) {
		return ResponseEntity.ok(this.service.getWorkflowInquireData(object));
	}

	@PostMapping("/initiateUpdateWorkflow")
	public ResponseEntity<Response> initiateUpdateWorkflow(@RequestBody Object object) {
		return ResponseEntity.ok(this.service.initiateUpdate(object));
	}

	@PostMapping("/completeUpdateWorkflow")
	public ResponseEntity<Response> completeUpdateWorkflow(@RequestBody Object object) {
		return ResponseEntity.ok(this.service.completeUpdate(object));
	}

	@PostMapping("compareWorkflowInquireDTO")
	public ResponseEntity<Response> compareWorkflowInquireDTO(@RequestBody Object object) {
		return ResponseEntity.ok(this.service.compareObjects(object));
	}

	@PostMapping("/updateBusinessObjectStatus")
	public ResponseEntity<Response> updateBusinessObjectStatus(@RequestBody Object object) {
		return ResponseEntity.ok(this.service.updateBusinessObjectStatus(object));
	}

}
