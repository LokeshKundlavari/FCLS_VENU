//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : StepsController.java                  	  //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Charm Bautista                              //
//     Written on                       : 07June2024                                  //
//     Code Review by                   : NA                                          //
//     Code Review on                   : NA		                                  //
//     Description                      : Controller class where it declares all the  //
//										  available API end-points                    //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.web;

import com.finexcore.fcls.usc.data.entity.ObjectEventStatus;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.ObjectEventStatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/objEveStatus")
@Tag(name = "Object Event Status APIs", description = "Available endpoints in this controller for testing and documentation")
public class ObjectEventStatusController extends GenericController<ObjectEventStatus> {

	private final ObjectEventStatusService service;

	public ObjectEventStatusController(GenericRepository<ObjectEventStatus> repository, ObjectEventStatusService service) {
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

}
