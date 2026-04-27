//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserTimeRegionAssoc					  	  //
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

@Data
@Entity
@Table(name = "TLS_USER_TIME_REGION_ASSOC")
public class UserTimeRegionAssoc implements Serializable, GenericEntity<UserTimeRegionAssoc> {

	private static final long serialVersionUID = -1153122219911841319L;

	@Transient
	private String busObjectCode = "UTA";

	@Id
	@Column(name = "UTA_RID_USER_TIME_REGION", length = 25)
	private String userTimeRegionRid;

	@Column(name = "UTA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JoinColumn(name = "UTA_RID_USER")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = UsersEntity.class)
	private UsersEntity userRid;

	@JoinColumn(name = "UTA_RID_TIME_REGION")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = TimeRegion.class)
	private TimeRegion timeRegionRid;

	@Column(name = "UTA_IND_MAIN_TIME_REGION", length = 1)
	private String isMainTimeRegion;

//	@Column(name = "UTA_IND_BEHALF_TIME_REGION", length = 1)
//	private String isBehalfOfTimeRegion="N";

	@Column(name = "UTA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "UTA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "UTA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "UTA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "UTA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "UTA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "UTA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "UTA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "UTA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "UTA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(UserTimeRegionAssoc source) {
		this.configurationRid = source.getConfigurationRid();
		this.userRid = source.getUserRid();
		this.timeRegionRid = source.getTimeRegionRid();
		this.isMainTimeRegion = source.getIsMainTimeRegion();
//		this.isBehalfOfTimeRegion = source.getIsBehalfOfTimeRegion();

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

	@Override
	public String getId() {
		return this.getUserTimeRegionRid();
	}

	@Override
	public UserTimeRegionAssoc createNewInstance() {
		UserTimeRegionAssoc newInstance = new UserTimeRegionAssoc();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setUserTimeRegionRid(rid);
		newInstance.update(this);
		return newInstance;
	}
}
