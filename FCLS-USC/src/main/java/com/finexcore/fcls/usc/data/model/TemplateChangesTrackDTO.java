package com.finexcore.fcls.usc.data.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TemplateChangesTrackDTO {

	private String operationType;
	private String oldValue;
	private String newValue;
	private String changedBy;
	private LocalDateTime changedTimeStamp;

}
