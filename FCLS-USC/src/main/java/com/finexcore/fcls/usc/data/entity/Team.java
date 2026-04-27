//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : Team										  //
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
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_TEAMS")
public class Team implements Serializable, GenericEntity<Team> {

	private static final long serialVersionUID = -689469704631051582L;

	@Transient
	private String busObjectCode = "TEA";

	@Id
	@Column(name = "TEA_RID_TEAM", length = 25)
	private String teamRid;

	@Column(name = "TEA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "TEA_CDE_TEAM", length = 10)
	private String teamCode;

	@Column(name = "TEA_NME_TEAM", length = 256)
	private String teamName;

	@Column(name = "TEA_DSC_TEAM", length = 1024)
	private String teamDescription;

	@Column(name = "TEA_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "TEA_CDE_MAIN_STATUS", length = 5)
	private String mainStatus;

	@Column(name = "TEA_CDE_SUB_STATUS", length = 5)
	private String subStatus;

	@Column(name = "TEA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "TEA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "TEA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "TEA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "TEA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "TEA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "TEA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "TEA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "TEA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "TEA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(Team source) {

		this.configurationRid = source.getConfigurationRid();
		this.teamCode = source.getTeamCode();
		this.teamName = source.getTeamName();
		this.teamDescription = source.getTeamDescription();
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
		return this.getTeamRid();
	}

	@Override
	public Team createNewInstance() {
		Team newInstance = new Team();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setTeamRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
