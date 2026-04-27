package com.finexcore.fcls.usc.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.service.NoticeTemplateService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RequestMapping("/noticeTemplate")
@RestController
@RequiredArgsConstructor
public class NoticeTemplateController {
	
	private final NoticeTemplateService noticeTemplateService;
	
	@PostMapping("/createNoticeTemplate")
	public ResponseEntity<Response> createNoticeTemplate(@RequestBody Object object) {
		return ResponseEntity.ok(this.noticeTemplateService.createNoticeTemplate(object));

	}

}
