//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : GlobalExceptionHandler                      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 18Dec2023                                   //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   : (Review on date)                            //
//     Description                      : Global Exception Handler where all 		  //
//										  the custom exceptions are handled 		  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.utils;

import java.util.Collections;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.finexcore.fcls.usc.data.model.CustomException;
import com.finexcore.fcls.usc.data.model.MessageException;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusResp;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.service.MsgConfigService;

import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {
	private final MsgConfigService msgService;

	@ExceptionHandler(CustomException.class)
	public ResponseEntity<Response> customeExceptionHandler(CustomException ex) {

		Response response = new Response();
		StatusResp statusResp = new StatusResp();
		statusResp.setStatus("ERROR");
		statusResp.setSuccess(false);
		statusResp.setMessage(ex.getMessage());
		StatusRespError obj = new StatusRespError(ex.getMessageType(), ex.getMessageId(),
				ex.getMessageType() + " : " + ex.getMessageId() + " - " + ex.getMessageDisplay());
		statusResp.setErrors(Collections.singletonList(obj));
		response.setStatusResponse(statusResp);
		log.error("Error occurred : {}", statusResp);
		return new ResponseEntity<Response>(response, HttpStatus.OK);
	}

	@ExceptionHandler(MessageException.class)
	public ResponseEntity<Response> messageExceptionHandler(MessageException ex) {
		MsgConfigResponse msgResp = null;
		if (StringUtils.isBlank(ex.getParam())) {
			msgResp = msgService.getMsgDisplayWithOutParam(ex.getMessageId());
		} else {
			msgResp = msgService.getMessageByIdSingleParam(ex.getMessageId(), ex.getParam());
		}

		Response response = new Response();
		StatusResp statusResp = new StatusResp();
		statusResp.setStatus(ex.getStatus() == null ? "ERROR" : ex.getStatus().getCode());
		statusResp.setSuccess(false);
		statusResp.setMessage(ex.getStatus() == null ? ex.getMessage() : ex.getStatus().getDesc());
		StatusRespError obj = new StatusRespError(msgResp.getMsgType(), ex.getMessageId(),
				msgResp.getMsgType() + " : " + ex.getMessageId() + " - " + msgResp.getDesc());
		statusResp.setErrors(Collections.singletonList(obj));
		response.setStatusResponse(statusResp);
		log.error("Error occurred : {}", statusResp);
		return new ResponseEntity<Response>(response, HttpStatus.OK);
	}

}
