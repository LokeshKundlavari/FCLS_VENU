package com.finexcore.fcls.usc.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.service.StepOutputCategoryService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RequestMapping("/outputCategory")
@RestController
@RequiredArgsConstructor
public class StepOutputCategoryController {

	private final StepOutputCategoryService stepOutputCategoryService;

	@PostMapping("/createStepOutputCategory")
	public ResponseEntity<Response> createStepOutputCategory(@RequestBody Object object) {
		return ResponseEntity.ok().body(stepOutputCategoryService.createStepOutputCategory(object));
	}

	@PostMapping("/getAllStepOutputCategories")
	public ResponseEntity<Response> getAllStepOutputCategories(@RequestBody Object object) {
		return ResponseEntity.ok(this.stepOutputCategoryService.getAllStepOutputCategories(object));
	}
}
