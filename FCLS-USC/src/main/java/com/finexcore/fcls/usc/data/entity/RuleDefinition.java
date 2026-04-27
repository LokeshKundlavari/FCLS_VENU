//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : RuleDefinition						      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 22 May 2024                                 //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   :  ?                                          //
//     Description                      : Declaration of objects to validate the table//
//  									  in database and to create/read data in JSON //
//										  format to perform database transaction	  // 
//                                                                                    //  
//************************************************************************************//
package com.finexcore.fcls.usc.data.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_RULE_DEFINITION")
public class RuleDefinition implements Serializable, GenericEntity<RuleDefinition> {

	private static final long serialVersionUID = 8934444961079364941L;

	@JsonIgnore
	@Transient
	private String busObjectCode = "RUD";

	@Id
	@Column(name = "RUD_RID_RULE_DEFINITION", length = 25)
	private String ruleDefinitionRid;

	@Column(name = "RUD_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "RUD_CDE_RULE_DEFINITION", length = 20)
	private String ruleDefinitionCode;

	@Column(name = "RUD_NME_RULE_DEFINITION", length = 256)
	private String ruleDefinitionName;

	@Column(name = "RUD_DSC_RULE_DESCRIPTION", length = 1024)
	private String ruleDefinitionDesc;

	@Column(name = "RUD_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "RUD_RID_MODULE", length = 25)
	private String moduleRid;
	
	@Transient
//	@Column(name = "RUD_NME_MODULE", length = 256)
	private String moduleName;
	
	@Transient
	private String moduleCode;

	@Column(name = "RUD_RID_SUB_MODULE", length = 25)
	private String subModuleRid;

	@Transient
//	@Column(name = "RUD_NME_SUB_MODULE", length = 256)
	private String subModuleName;
	
	@Transient
	private String subModuleCode;
	
	@Column(name = "RUD_RID_EVENT", length = 25)
	private String eventRid;
	
	@Transient
//	@Column(name = "RUD_NME_EVENT", length = 256)
	private String eventName;

	@Column(name = "RUD_RID_EVENT_STEP", length = 25)
	private String eventStepRid;

	@Transient
//	@Column(name = "RUD_NME_EVENT_STEP", length = 256)
	private String eventStepName;

	@Column(name = "RUD_CDE_RULE_OUTPUTTYPE", length = 50)
	private String outputType;

	@Column(name = "RUD_RID_OUTPUT", length = 25)
	private String outputRid;
	
	@Column(name = "RUD_IND_CARRY_FORWARD", length = 1)
	private String carryForward;

	@Column(name = "RUD_TXT_RULE_PATTERN", length = 1024)
	private String rulePattern;
	
	@Column(name = "RUD_CDE_MAIN_STATUS", length = 5)
	private String mainStatus;

	@Column(name = "RUD_CDE_SUB_STATUS", length = 5)
	private String subStatus;


	@Column(name = "RUD_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "RUD_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "RUD_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "RUD_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "RUD_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "RUD_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "RUD_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "RUD_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "RUD_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "RUD_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(RuleDefinition source) {

		this.configurationRid = source.getConfigurationRid();
		this.ruleDefinitionName = source.getRuleDefinitionName();
		this.ruleDefinitionDesc = source.getRuleDefinitionDesc();
		this.isActive = source.getIsActive();

		this.moduleRid = source.getModuleRid();
		this.subModuleRid = source.getSubModuleRid();
		this.eventRid = source.getEventRid();
		this.eventStepRid = source.getEventStepRid();

		this.outputType = source.getOutputType();
		this.outputRid = source.getOutputRid();
		this.rulePattern = source.getRulePattern();
		
		this.carryForward=source.getCarryForward();
		
		this.mainStatus=source.getMainStatus();
		this.subStatus=source.getSubStatus();

		this.createUserId = source.getCreateUserId();
		this.createTimestamp = source.getCreateTimestamp();
		this.createCountry = source.getCreateCountry();
		this.createLocation = source.getCreateLocation();
		this.createIP = source.getCreateIP();
		this.updateUserId = source.getUpdateUserId();
		this.updateTimestamp = source.getUpdateTimestamp();
		this.updateCountry = source.getUpdateCountry();
		this.updateLocation = source.getUpdateLocation();
		this.updateIP = source.getUpdateIP();
	}

	@Override
	public String getId() {
		return this.getRuleDefinitionRid();
	}

	@Override
	public RuleDefinition createNewInstance() {
		RuleDefinition newInstance = new RuleDefinition();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setRuleDefinitionRid(rid);
		newInstance.setRuleDefinitionCode("RUL%s".formatted(System.currentTimeMillis()));
		newInstance.update(this);
		return newInstance;
	}
}
