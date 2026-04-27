//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : RuleCondition							      //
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
import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.finexcore.fcls.usc.data.AbsoluteRelative;
import com.finexcore.fcls.usc.data.AttributeType;
import com.finexcore.fcls.usc.data.DateAbbreviation;
import com.finexcore.fcls.usc.data.DateRelativeTo;
import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.data.types.RuleConditionOperator;
import com.finexcore.fcls.usc.data.types.RulesCompare;
import com.finexcore.fcls.usc.data.types.RulesOperator;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_RULE_CONDITION")
public class RuleCondition implements Serializable, GenericEntity<RuleCondition> {

	private static final long serialVersionUID = -5950683664284107415L;

	@JsonIgnore
	@Transient
	private String busObjectCode = "RUC";

	@Id
	@Column(name = "RUC_RID_RULE_CONDITION", length = 25)
	private String ruleConditionRid;

	@Column(name = "RUC_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "RUC_RID_RULE_DEFINITION", length = 25)
	private String ruleDefinitionRid;

	@Column(name = "RUC_CDE_RULE_LEFT_VALUE_FIELD", length = 100)
	private String compareValueFrom;

	@Column(name = "RUC_CDE_RULE_COMPARE_WITH", length = 20)
	@Enumerated(EnumType.STRING)
	private AttributeType fieldType;

	@Column(name = "RUC_CDE_RULE_COMPARE_OPERATOR", length = 20)
	@Enumerated(EnumType.STRING)
	private RulesOperator operator;

	@Column(name = "RUC_CDE_FIELD_CATEGORY", length = 10)
	@Enumerated(EnumType.STRING)
	private RulesCompare compareCategory;

	@Column(name = "RUC_CDE_RULE_RIGHT_VALUE_FIELD", length = 100)
	private String compareValueTo;

	@Column(name = "RUC_CDE_RULE_RIGHT_SPECIFIC_VALUE", length = 1024)
	private String compareSpecificValue;

	@Column(name = "RUC_NUM_DATE_ABBREVATION_NO", length = 5)
	private Integer dateAbbreviationNo;

	@Column(name = "RUC_CDE_ABSOLUTE_RELATIVE", length = 20)
	@Enumerated(EnumType.STRING)
	private AbsoluteRelative absoluteRelative;

	@Column(name = "RUC_CDE_DATE_ABBREVIATION", length = 20)
	@Enumerated(EnumType.STRING)
	private DateAbbreviation dateAbbreviation;

	@Column(name = "RUC_CDE_DATE_RELATIVE_TO", length = 20)
	@Enumerated(EnumType.STRING)
	private DateRelativeTo dateRelativeTo;

	@Column(name = "RUC_IND_FX_CONVERT", length = 1)
	private String isFxConvert;

	@Column(name = "RUC_IND_SPOT_FX", length = 1)
	private String isSpotFx;

	@Column(name = "RUC_NUM_FX_RATE", precision = 31, scale = 5)
	private BigDecimal fxRate;

	@Column(name = "RUC_CDE_GROUP", length = 3)
	private String groupId;

	@Column(name = "RUC_INT_GROUP_SEQUENCE", length = 3)
	private Integer groupSequence;

	@Column(name = "RUC_CDE_SUB_GROUP", length = 3)
	private String subGroupId;

	@Column(name = "RUC_INT_SUB_GROUP_SEQUENCE", length = 3)
	private Integer subGroupSequence;

	@Column(name = "RUC_INT_CONDITION_SEQUENCE", length = 3)
	private Integer conditionSequence;

	@Column(name = "RUC_CDE_NEXT_COND", length = 3)
	@Enumerated(EnumType.STRING)
	private RuleConditionOperator nextRuleCondOp;

	@Column(name = "RUC_CDE_NEXT_GROUP_COND", length = 3)
	@JsonProperty("nextGroupCondOp")
	@Enumerated(EnumType.STRING)
	private RuleConditionOperator nextGroupCondOp;

	@Column(name = "RUC_CDE_NEXT_SUBGROUP_COND", length = 3)
	@JsonProperty("nextSubGroupCondOp")
	@Enumerated(EnumType.STRING)
	private RuleConditionOperator nextSubGroupCondOp;

	@Column(name = "RUC_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "RUC_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "RUC_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "RUC_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "RUC_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "RUC_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "RUC_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "RUC_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "RUC_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "RUC_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(RuleCondition source) {

		this.configurationRid = source.getConfigurationRid();
		this.ruleDefinitionRid = source.getRuleDefinitionRid();

		this.compareValueFrom = source.getCompareValueFrom();
		this.fieldType = source.getFieldType();
		this.operator = source.getOperator();
		this.compareCategory = source.getCompareCategory();
		this.compareValueTo = source.getCompareValueTo();
		this.compareSpecificValue = source.getCompareSpecificValue();

		this.dateAbbreviationNo = source.getDateAbbreviationNo();
		this.absoluteRelative = source.getAbsoluteRelative();
		this.dateAbbreviation = source.getDateAbbreviation();
		this.dateRelativeTo = source.getDateRelativeTo();

		this.isFxConvert = source.getIsFxConvert();
		this.isSpotFx = source.getIsSpotFx();

		this.groupId = source.getGroupId();
		this.groupSequence = source.getGroupSequence();
		this.subGroupId = source.getSubGroupId();
		this.subGroupSequence = source.getSubGroupSequence();
		this.conditionSequence = source.getConditionSequence();

		this.nextRuleCondOp = source.getNextRuleCondOp();

		this.nextGroupCondOp = source.getNextGroupCondOp();
		this.nextSubGroupCondOp = source.getNextSubGroupCondOp();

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
		return this.getRuleConditionRid();
	}

	@Override
	public RuleCondition createNewInstance() {
		RuleCondition newInstance = new RuleCondition();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setRuleConditionRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
