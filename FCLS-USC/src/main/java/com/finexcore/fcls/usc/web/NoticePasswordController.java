package com.finexcore.fcls.usc.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.NoticePassword;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.NoticePasswordService;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/noticePassword")
public class NoticePasswordController extends GenericController<NoticePassword> {

	private final NoticePasswordService noticePasswordService;

	public NoticePasswordController(GenericRepository<NoticePassword> repository,
			NoticePasswordService noticePasswordService) {
		super(repository);
		this.noticePasswordService = noticePasswordService;
	}

	@PostMapping("/createNoticePassword")
	public ResponseEntity<Response> createNoticePassword(@RequestBody Object request) {
		return ResponseEntity.ok().body(this.noticePasswordService.createNoticePassword(request));
	}

	@PostMapping("/validateNoticePassword")
	public ResponseEntity<Response> validateBranch(@RequestBody Object request) {
		return ResponseEntity.ok().body(this.noticePasswordService.validateNoticePassword(request));
	}

}