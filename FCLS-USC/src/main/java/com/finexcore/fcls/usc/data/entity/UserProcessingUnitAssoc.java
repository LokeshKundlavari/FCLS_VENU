//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: UserProcessingUnitAssoc											// 
//	Company						: FINEXCORE Software Solutions										// 
//	Written by					: Lakshit Sharma													// 
//	Written on					: 02-Jan-2024														// 
//	Code Review by				: Code reviewed name												// 
//	Code Review on				: Review on date in DD-MMM-YYYY										// 
//	Description					: Description of the program/class/routine							// 
//																									// 
//**************************************************************************************************// 
package com.finexcore.fcls.usc.data.entity;


import java.io.Serializable;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import com.finexcore.fcls.usc.data.model.GenericEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_USER_PROC_ASSOC")
public class UserProcessingUnitAssoc implements Serializable, GenericEntity<UserProcessingUnitAssoc> {

	private static final long serialVersionUID = -8385039964517369309L;


	@Transient
	private String busObjectCode = "UPA";
	
	
	@Id
	@Column(name = "UPA_RID_USER_PORC_ASSOC", length = 25)
	private String userProcessingUnitRid;

	@JoinColumn(name = "UPA_RID_PROCESSING_UNIT")
	@ManyToOne(fetch=FetchType.EAGER,targetEntity = ProcessingUnit.class)
	private ProcessingUnit processingUnitRid;
	
	@JoinColumn(name = "UPA_RID_USER")
	@ManyToOne(fetch=FetchType.EAGER,targetEntity = UsersEntity.class)
	private UsersEntity userRid;

	@Column(name = "UPA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "UPA_IND_MAIN_PROCESSING_UNIT", length = 1)
	private String isMainProcessingUnit;

	@Column(name = "UPA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "UPA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "UPA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "UPA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "UPA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "UPA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "UPA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "UPA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "UPA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "UPA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(UserProcessingUnitAssoc source) {
		this.configurationRid = source.getConfigurationRid();
		this.userRid = source.getUserRid();
		this.processingUnitRid = source.getProcessingUnitRid();
		this.isMainProcessingUnit= source.getIsMainProcessingUnit();
		this.createUserId = source.getCreateUserId();
		this.createTimestamp = source.getCreateTimestamp();
		this.createCountry = source.getCreateCountry();
		this.createLocation = source.getCreateLocation();
		this.createIP = source.getCreateIP();
		this.updateUserId = source.getUpdateUserId();
		this.updateTimestamp = source.getUpdateTimestamp();
		this.updateCountry = source.getUpdateCountry();
		this.updateLocation = source.getUpdateLocation();
		this.updateLocation = source.getUpdateLocation();
	}

	@Override
	public String getId() {
		return this.getUserProcessingUnitRid();
	}

	@Override
	public UserProcessingUnitAssoc createNewInstance() {
		UserProcessingUnitAssoc newInstance = new UserProcessingUnitAssoc();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setUserProcessingUnitRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}

