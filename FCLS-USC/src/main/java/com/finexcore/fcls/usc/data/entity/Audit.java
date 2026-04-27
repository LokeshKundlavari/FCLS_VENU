//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : Audit									      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 01 Jan 2024                                 //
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

import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import com.finexcore.fcls.usc.data.model.GenericEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Builder
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "TLS_AUDIT")
public class Audit implements Serializable, GenericEntity<Audit> {

	private static final long serialVersionUID = -6798061949512041900L;

	@Transient
	private final String busObjectCode = "AUD";

	@Id
	@Column(name = "AUD_RID_AUDIT", length = 25)
	private String auditRid;

	@Column(name = "AUD_RID_CONFIGURATION", length = 25)
	private String configurationRid;
	
	@Column(name = "AUD_RID_MODULE", length = 25)
	private String moduleRid;

	@Column(name = "AUD_RID_SUB_MODULE", length = 25)
	private String subModuleRid;

	@Column(name = "AUD_RID_EVENT", length = 25)
	private String eventRid;

	@Column(name = "AUD_RID_USER", length = 25)
	private String userRid;

	@Column(name = "AUD_CDE_ACTIVITY", length = 20)
	private String activityCode;

	@Column(name = "AUD_NME_ACTIVITY", length = 256)
	private String activityName;

	@Column(name = "AUD_DSC_ACTIVITY", length = 1024)
	private String activityDescription;

	@Column(name = "AUD_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "AUD_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "AUD_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "AUD_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "AUD_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "AUD_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "AUD_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "AUD_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "AUD_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "AUD_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(Audit source) {

		this.configurationRid = source.getConfigurationRid();
		this.moduleRid = source.getModuleRid();
		this.subModuleRid = source.getSubModuleRid();
		this.eventRid = source.getEventRid();

		this.userRid = source.getUserRid();

		this.activityCode = source.getActivityCode();
		this.activityName = source.getActivityName();
		this.activityDescription = source.getActivityDescription();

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
		return this.getAuditRid();
	}

	@Override
	public Audit createNewInstance() {
		Audit newInstance = Audit.builder().build();
		String rid = UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode());
		newInstance.setAuditRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
