package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class UserFunctionDTO {
	
	List<UFModuleDTO> moduleData=new ArrayList<>();
	List<UFSubModuleDTO> subModuleData=new ArrayList<>();
	List<UFEventDTO> eventData=new ArrayList<>();
	List<UFEventStepDTO> eventStepData=new ArrayList<>();

}
