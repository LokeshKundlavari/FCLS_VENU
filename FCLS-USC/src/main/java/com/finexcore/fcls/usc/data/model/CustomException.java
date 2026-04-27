package com.finexcore.fcls.usc.data.model;

import lombok.Getter;
import lombok.Setter;

//@Data
@Getter
@Setter
public class CustomException extends RuntimeException {

	private static final long serialVersionUID = -8848823465161375633L;

	private String messageDisplay;

	private String messageId;

	private String messageType;
	
	private String message;

	public CustomException(String messageType,String message,String messageId, String messageDisplay) {
		this.messageDisplay = messageDisplay;
		this.messageId = messageId;
		this.messageType = messageType;
		this.message=message;
	}

}
