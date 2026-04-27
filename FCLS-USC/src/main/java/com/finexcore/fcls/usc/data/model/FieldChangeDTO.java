package com.finexcore.fcls.usc.data.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FieldChangeDTO {

	private String fieldName;
	private Object oldValue;
	private Object newValue;
	private String fieldType;

}
