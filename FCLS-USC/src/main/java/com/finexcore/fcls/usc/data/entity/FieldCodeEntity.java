//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: FieldCodeEntity													// 
//	Company				: FINEXCORE Software Solutions												// 
//	Written by				: Lakshit Sharma														// 
//	Written on				: 03-Jan-2024															// 
//	Code Review by			: Code reviewed name													// 
//	Code Review on			: Review on date in DD-MMM-YYYY											// 
//	Description				: Description of the program/class/routine								// 
//																									// 
//**************************************************************************************************// 
package com.finexcore.fcls.usc.data.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.utils.Constants;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_FIELD_CODES")
public class FieldCodeEntity implements Serializable, GenericEntity<FieldCodeEntity>{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 3078100237808240295L;

	@JsonIgnore
	@Transient
	private String busObjectCode = "FIC";
	
	@Id
	@Column(name = "FIC_RID_FIELD_CODES", length = 25)
	private String ridFieldCodes;
	
	@Column(name = "FIC_RID_MODULE",length = 25)
	private String ridModule;
	
	@Column(name = "FIC_RID_SUB_MODULE",length=25)
	private String ridSubModule;
	
	@Column(name="FIC_RID_EVENT",length=25)
	private String ridEvent;
	
	@Column(name = "FIC_TXT_FIELD_CODE", length = 50)
	private String fieldCode;
	
	@Column(name = "FIC_TXT_ATTRIBUTE_NAME", length = 50)
	private String attributeName;
	
	@Column(name = "FIC_TXT_FIELD_CODE_TYPE", length = 20)
	private String fieldCodeType;
	
	/*** For Summary Screen Implementation adding the Below 3 Columns Additionally
	 * BRA_IND_CARD_VIEW
	 * BRA_IND_SPLIT_VIEW
	 * BRA_IND_OVERVIEW
	 * Below is the Solution Approch
	 * Based on Module, submodule will return multiple list of field codes
		1. for Table view
		2. card view Screen (for card view out of all field code will mark some as active in card view column)
		3. Split View Screen (for Split view out of all field code will mark some as active in Split view column)
		4. Overview Screen (for Overview view out of all field code will mark some as active in Overview view column) 
	 ***/
	
	@Column(name = "FIC_IND_CARD_VIEW", length = 1)
	private String isCardView;
	
	@Column(name = "FIC_IND_SPLIT_VIEW", length = 1)
	private String isSplitView;
	
	@Column(name = "FIC_IND_OVERVIEW", length = 1)
	private String isOverView;
	
	@Column(name = "FIC_IND_COMMOM", length = 1)
	private String isCommon;
	
	@Column(name = "FIC_RID_REC_CREATE_USER", length = 25)
	private String createUserId;
	
	@Column(name = "FIC_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;
	
	@Column(name = "FIC_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;
	
	@Column(name = "FIC_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;
	
	@Column(name = "FIC_TXT_REC_CREATE_IP", length = 16)
	private String createIP;
	
	@Column(name = "FIC_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;
	
	@Column(name = "FIC_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;
	
	@Column(name = "FIC_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;
	
	@Column(name = "FIC_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;
	
	@Column(name = "FIC_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;


	@Override
	public void update(FieldCodeEntity source) {
		
		this.ridModule = source.getRidModule();
		this.ridSubModule = source.getRidSubModule();
		this.ridEvent=source.getRidEvent();
		this.fieldCode=source.getFieldCode();
		this.attributeName=source.getAttributeName();
		this.fieldCodeType=source.getFieldCodeType();
		this.isCardView=source.getIsCardView();
		this.isSplitView=source.getIsSplitView();
		this.isOverView=source.getIsOverView();
		this.isCommon = source.getIsCommon();
		this.createUserId = source.getCreateUserId();
		this.createTimestamp = source.getCreateTimestamp();
		this.createCountry = source.getCreateCountry();
		this.createLocation = source.getCreateLocation();
		this.createIP = source.getCreateIP();
		this.updateUserId = source.getUpdateUserId();
		this.updateTimestamp = source.getUpdateTimestamp();
		this.updateCountry = source.getUpdateCountry();
		this.updateLocation = source.getUpdateLocation();
		this.updateIP=source.getUpdateIP();

	}

	@JsonIgnore
	@Override
	public String getId()
	{
		return this.getRidFieldCodes();
	}

	@Override
	public FieldCodeEntity createNewInstance()
	{
		FieldCodeEntity newInstance = new FieldCodeEntity();
		newInstance.setRidFieldCodes(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}
}
