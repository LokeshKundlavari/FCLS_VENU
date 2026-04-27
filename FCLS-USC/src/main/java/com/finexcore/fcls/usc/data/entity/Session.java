//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : Session								      //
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

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import com.finexcore.fcls.usc.data.model.GenericEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_USER_SESSIONS")
@JsonIgnoreProperties(ignoreUnknown=true)
public class Session implements Serializable, GenericEntity<Session> {

	private static final long serialVersionUID = 5407616834126360771L;

	@Transient
	private String busObjectCode = "USS";

	@Id
	@Column(name = "USS_RID_USER_SESSION", length = 25)
	private String sessionRid;

	@Column(name = "USS_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "USS_TXT_SESSION_ID", length = 1024)
	private String sessionId;

	@Column(name = "USS_RID_USER", length = 25)
	private String userRid;

	@Column(name = "USS_TSP_SESSION_START")
	private LocalDateTime sessionStartTime;

	@Column(name = "USS_TSP_SESSION_END")
	private LocalDateTime sessionEndTime;

	@Column(name = "USS_CDE_SESSION_END_TYPE", length = 10)
	private String sessionEndType;							// IDLETIMEOT, LOGOUT, APPCRASH

	@Column(name = "USS_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "USS_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "USS_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "USS_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "USS_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "USS_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "USS_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "USS_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "USS_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "USS_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "USS_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(Session source) {

		this.configurationRid = source.getConfigurationRid();
		this.sessionId = source.getSessionId();
		this.userRid = source.getUserRid();

		this.sessionStartTime = source.getSessionStartTime();
		this.sessionEndTime = source.getSessionEndTime();
		this.sessionEndType = source.getSessionEndType();
		this.isActive = source.getIsActive();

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
		return this.getSessionRid();
	}

	@Override
	public Session createNewInstance() {
		Session newInstance = new Session();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setSessionRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
