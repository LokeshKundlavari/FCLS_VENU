package com.finexcore.fcls.usc.data.model;

import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;

import lombok.Getter;

@Getter
public class MessageException extends RuntimeException {

	private static final long serialVersionUID = 2052185922375100425L;

	private InternalMsgRespEnum status;

	private String messageId;

	private String param;

	public MessageException(InternalMsgRespEnum status, String messageId, String param) {
		this.messageId = messageId;
		this.param = param;
		this.status = status;
	}
	
	public MessageException(InternalMsgRespEnum status, String messageId) {
		this.messageId = messageId;
		this.status = status;
	}

}
