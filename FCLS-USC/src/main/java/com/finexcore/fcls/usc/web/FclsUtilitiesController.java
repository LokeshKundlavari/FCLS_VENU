//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : FclsUtilitiesController.java               //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Charm Bautista                              //
//     Written on                       : NA                                          //
//     Code Review by                   : NA                                          //
//     Code Review on                   : 09March2024                                 //
//     Description                      : Controller class where it declares all the  //
//										  available API end-points                    //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.web;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.service.FclsUtilitiesService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/utils")
@Tag(name = "Utilities APIs", description = "Available endpoints in this controller for testing and documentation")
public class FclsUtilitiesController {

	private final FclsUtilitiesService service;

	public FclsUtilitiesController(FclsUtilitiesService service) {
		this.service = service;
	}
	
	@PostMapping(value = "/getCountryDetails", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Get the data from db", description = "Provides the data with status based on the result of the process", responses = {
			@ApiResponse(content = @Content(schema = @Schema(implementation = Response.class))) })
	public ResponseEntity<Response> getCountryDetails(@RequestBody Object request) {
		return ResponseEntity.ok(service.getCountryDetails(request));
	}

	@PostMapping(value = "/getLocationDetails", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Get the data from db", description = "Provides the data with status based on the result of the process", responses = {
			@ApiResponse(content = @Content(schema = @Schema(implementation = Response.class))) })
	public ResponseEntity<Response> getLocationDetails(@RequestBody Object request) {
		return ResponseEntity.ok(service.getLocationDetails(request));
	}

	@PostMapping(value = "/getCountries", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Get the data from JSON file", description = "Provides the data with status based on the result of the process", responses = {
			@ApiResponse(content = @Content(schema = @Schema(implementation = Response.class))) })
	public ResponseEntity<Response> getCountries(@RequestBody Object request) {
		return ResponseEntity.ok(service.getCountries(request));
	}

	@PostMapping(value = "/getLocation", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Get the data based from JSON file", description = "Provides the data with status based on the result of the process", responses = {
			@ApiResponse(content = @Content(schema = @Schema(implementation = Response.class))) })
	public ResponseEntity<Response> getLocation(@RequestBody Object request) {
		return ResponseEntity.ok(service.getLocation(request));
	}
	
	@PostMapping(value = "/getLdapUsers", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(summary = "Test the LDAP connection", description = "To test the LDAP connection, if the configuration is correct by passing the details", responses = {
			@ApiResponse(content = @Content(schema = @Schema(implementation = Response.class))) })
	public ResponseEntity<Response> ldapConnection(@RequestBody Object request) {
		return ResponseEntity.ok(service.ldapConnection(request));
	}

}
