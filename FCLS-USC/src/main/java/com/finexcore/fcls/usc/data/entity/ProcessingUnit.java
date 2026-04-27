//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : ProcessingUnit						      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Raudha Ahmed                 		          //
//     Written on                       : 28 Dec 2023                                 //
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

import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;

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
@Table(name = "TLS_PROCESSING_UNITS")
public class ProcessingUnit implements Serializable, GenericEntity<ProcessingUnit> {

	private static final long serialVersionUID = 1949348463842839209L;

	@Transient
	private String busObjectCode = "PRU";

	@Id
	@Column(name = "PRU_RID_PROCESSING_UNIT", length = 25)
	private String processingUnitRid;

	@JoinColumn(name = "PRU_RID_BANK")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Bank.class)
	private Bank bankRid;

	@Column(name = "PRU_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "PRU_CDE_PROCESSING_UNIT", length = 10)
	private String processingUnitCode;

	@Column(name = "PRU_NME_PROCESSING_UNIT", length = 256)
	private String processingUnitName;

	@Column(name = "PRU_DSC_PROCESSING_UNIT", length = 1024)
	private String processingUnitDescription;

	@Column(name = "PRU_IND_MAIN_PROC", length = 1)
	private String isMainProcessingUnit;

	@Column(name = "PRU_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "PRU_CDE_PROC_COUNTRY", length = 2)
	private String processingCountry;

	@Column(name = "PRU_CDE_PROC_LOCATION", length = 3)
	private String processingLocation;

	@Column(name = "PRU_CDE_MAIN_STATUS", length = 5)
	private String mainStatus;

	@Column(name = "PRU_CDE_SUB_STATUS", length = 5)
	private String subStatus;

	@Column(name = "PRU_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "PRU_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "PRU_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "PRU_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "PRU_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "PRU_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "PRU_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "PRU_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "PRU_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "PRU_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(ProcessingUnit source) {
		this.configurationRid = source.getConfigurationRid();
		this.bankRid = source.getBankRid();
		this.processingUnitCode = source.getProcessingUnitCode();
		this.processingUnitName = source.getProcessingUnitName();
		this.processingUnitDescription = source.getProcessingUnitDescription();

		this.isMainProcessingUnit = source.getIsMainProcessingUnit();
		this.isActive = source.getIsActive();
		this.processingCountry = source.getProcessingCountry();
		this.processingLocation = source.getProcessingLocation();

		this.mainStatus = source.getMainStatus();
		this.subStatus = source.getSubStatus();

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
		return this.getProcessingUnitRid();
	}

	@Override
	public ProcessingUnit createNewInstance() {
		ProcessingUnit newInstance = new ProcessingUnit();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setProcessingUnitRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
