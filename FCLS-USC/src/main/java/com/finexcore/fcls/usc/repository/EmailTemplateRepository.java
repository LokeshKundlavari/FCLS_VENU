package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.EmailTemplate;

public interface EmailTemplateRepository extends GenericRepository<EmailTemplate> {

	EmailTemplate findByIsActive(String actOrInact);
}
