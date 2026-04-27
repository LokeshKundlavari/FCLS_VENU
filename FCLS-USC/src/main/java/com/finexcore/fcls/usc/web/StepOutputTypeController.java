package com.finexcore.fcls.usc.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.service.StepOutputTypeService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@RequestMapping("/stepOutputType")
@RestController
public class StepOutputTypeController {

	private final StepOutputTypeService stepOutputTypeService;

	@PostMapping("/createStepOutputType")
	public ResponseEntity<Response> createStepOutputType(@RequestBody Object stepOutputType) {
		return ResponseEntity.ok().body(this.stepOutputTypeService.createStepOutputType(stepOutputType));
	}

	@PostMapping("/getStepOutputTypes")
	public ResponseEntity<Response> getStepOutputTypes(
			@RequestBody Object stepOutputTypeCategoryRid) {
		return ResponseEntity
				.ok(this.stepOutputTypeService.getStepOutputTypes(stepOutputTypeCategoryRid));
	}

}
