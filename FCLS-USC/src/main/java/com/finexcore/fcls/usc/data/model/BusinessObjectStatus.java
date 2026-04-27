package com.finexcore.fcls.usc.data.model;

import lombok.Data;

@Data
public class BusinessObjectStatus {

	private String businessObjectRid;
	private String mainStatus;
	private String subStatus;
	private String ridEvent;

}
