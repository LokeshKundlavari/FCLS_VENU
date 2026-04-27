//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : EventHeaderController.java                  //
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
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.EventHeaderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/eventHeader")
@Tag(name = "Event Header APIs", description = "Available endpoints in this controller for testing and documentation")
public class EventHeaderController extends GenericController<EventHeader> {

	private final EventHeaderService service;

	public EventHeaderController(GenericRepository<EventHeader> repository, EventHeaderService service) {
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

	@PostMapping("/createEventHeaderRecord")
	public ResponseEntity<Response> createEventHeaderRecord(@RequestBody Object object) {
		return ResponseEntity.ok(this.service.createEventHeaderRecord(object));
	}
	
	@PostMapping(value = "/getDataByStatus", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Get the data based on status", description = "Fetch event header records by status. To fetch multiple statuses, use comma seperated", responses = {
			@ApiResponse(content = @Content(schema = @Schema(implementation = Response.class))) })
	public ResponseEntity<Response> getDataByStatus(@RequestBody JsonNode request) {
		return ResponseEntity.ok(service.getEventsByStatus(request));
	}
}
