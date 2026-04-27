package com.finexcore.fcls.usc.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.EmailTemplate;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.EmailTemplateService;

@CrossOrigin(origins = "*")
@RequestMapping("/emailTemplate")
@RestController
public class EmailTemplateController extends GenericController<EmailTemplate> {

	private final EmailTemplateService emailTemplateService;

	public EmailTemplateController(GenericRepository<EmailTemplate> repository,
			EmailTemplateService emailTemplateService) {
		super(repository);
		this.emailTemplateService = emailTemplateService;
	}

	@PostMapping("/createEmailTemplate")
	public ResponseEntity<Response> createEmailTemplate(@RequestBody Object emailTemplate) {
		return ResponseEntity.ok().body(this.emailTemplateService.createEmailTemplate(emailTemplate));
	}

}