//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : TimeRegion						  		  //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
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
@Table(name = "TLS_TIME_REGIONS")
public class TimeRegion implements Serializable, GenericEntity<TimeRegion> {

	private static final long serialVersionUID = 1101505560045857144L;

	@Transient
	private String busObjectCode = "TIR";

	@Id
	@Column(name = "TIR_RID_TIME_REGION", length = 25)
	private String timeRegionRid;

	@Column(name = "TIR_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JoinColumn(name = "TIR_RID_BANK")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Bank.class)
	private Bank bankRid;

	@Column(name = "TIR_CDE_TIME_REGION", length = 10)
	private String timeRegionCode;

	@Column(name = "TIR_NME_TIME_REGION", length = 256)
	private String timeRegionName;

	@Column(name = "TIR_DSC_TIME_REGION", length = 1024)
	private String timeRegionDescription;

	@Column(name = "TIR_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "TIR_CDE_MAIN_STATUS", length = 5)
	private String mainStatus;

	@Column(name = "TIR_CDE_SUB_STATUS", length = 5)
	private String subStatus;

	@Column(name = "TIR_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "TIR_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "TIR_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "TIR_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "TIR_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "TIR_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "TIR_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "TIR_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "TIR_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "TIR_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(TimeRegion source) {

		this.configurationRid = source.getConfigurationRid();
		this.bankRid = source.getBankRid();
		this.timeRegionCode = source.getTimeRegionCode();
		this.timeRegionName = source.getTimeRegionName();
		this.timeRegionDescription = source.getTimeRegionDescription();
		this.isActive = source.getIsActive();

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
		return this.getTimeRegionRid();
	}

	@Override
	public TimeRegion createNewInstance() {
		TimeRegion newInstance = new TimeRegion();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setTimeRegionRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
