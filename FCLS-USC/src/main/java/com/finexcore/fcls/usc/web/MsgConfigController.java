//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : MsgConfigController                         //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm B.                                    //
//		Written on                      : July2023                                    //
//		Code Review by                  : Waliu Faleye                                //
//		Code Review on                  : 17August2023                                //
//		Description                     : This class to declare all the API endpoints //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.web;

import java.util.List;

import com.finexcore.fcls.usc.data.model.MsgConfigRequest;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
//import org.springframework.web.bind.annotation.PatchMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;

import com.finexcore.fcls.usc.data.entity.ConfigMessages;
//import com.finexcore.fcls.usc.data.model.MsgConfigRequest;
//import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.repository.MsgConfigRepo;
import com.finexcore.fcls.usc.service.MsgConfigService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;


@CrossOrigin(origins = "*")
@RestController
@RequiredArgsConstructor
@RequestMapping("/msgConfig")
@Tag(name = "Config Messages APIs", description = "Available endpoints in this controller for testing and documentation")
public class MsgConfigController {
	
	private final MsgConfigService service;
	private final MsgConfigRepo repo;
	
	/**
	 * Description: This method get all the message config through bean and not in db
	 * Note       : <<To use this comment if there's modification in the method>>
	 * 
	 **/
	@GetMapping
	public List<ConfigMessages> getAllMessage() {
		return service.getAllMessage();
	}

	/**
	 * Description: This method get all the message config directly through db
	 * Note       : <<To use this comment if there's modification in the method>>
	 * 
	 **/
	@GetMapping("/db")
	public List<ConfigMessages> getAllDbMessage() {
		return repo.findAll(Sort.by(Sort.Direction.ASC, "msgCodeId"));
	}

	/**
	 * Description: This method will reload the bean and get the latest data
	 * Note       : <<To use this comment if there's modification in the method>>
	 * 
	 **/
	@GetMapping("/reload")
	public String reload() {
		return service.reload();
	}

	/**
	 * Description: This method is to add message in message config table
	 * Note       : <<To use this comment if there's modification in the method>>
	 * 
	 **/
	@PostMapping
	public ConfigMessages addMessage(@RequestBody ConfigMessages entity) {
		return service.addMessage(entity);
	}

	/**
	 * Description: This method is to update message in message config table
	 * Note       : <<To use this comment if there's modification in the method>>
	 * 
	 **/
	@PatchMapping
	public ConfigMessages updateMessage(@RequestBody ConfigMessages entity) {
		return service.updateMessage(entity);
	}

	/**
	 * Description: This method is to be called by every module to get the 
	 *              message by passing the id and parameter.
	 * Note       : <<To use this comment if there's modification in the method>>
	 * 
	 **/
	@GetMapping("/{msgId}")
	public MsgConfigResponse getMessage(@PathVariable(value = "msgId") String msgId,
										@RequestBody MsgConfigRequest req) {
		return service.getMessageByID(msgId, req);
	}

}
