package com.finexcore.fcls.usc.data.model;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class RestrictedPasswordEnquireDTO {

	private String fileName;

	private String createdUserRid;

	private String createdUserName;

	private String isActive;

	private String fileType;

	private LocalDateTime creationTimeStamp;

}
