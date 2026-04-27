package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;

import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.ProcessingUnit;

import lombok.Data;

@Data
public class ProcessingUnitInquireDTO {

	private ProcessingUnit processingUnit;

	private List<AssociationActiveDTO<Branch>> branches = new ArrayList<>(); // isActive

}
