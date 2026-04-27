package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class ExcelUserErrorDTO {
	private String userId;
	private List<StatusRespError> errors = new ArrayList<>();
}