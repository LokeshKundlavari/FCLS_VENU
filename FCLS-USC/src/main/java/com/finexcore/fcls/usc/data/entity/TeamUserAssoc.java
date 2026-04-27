//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : TeamUserAssoc					  			  //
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
@Table(name = "TLS_TEAM_USER_ASSOC")
public class TeamUserAssoc implements Serializable, GenericEntity<TeamUserAssoc> {

	private static final long serialVersionUID = -1114975584772173550L;

	@Transient
	private String busObjectCode = "TUA";

	@Id
	@Column(name = "TUA_RID_TEAM_USER", length = 25)
	private String teamUserRid;

	@Column(name = "TUA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JoinColumn(name = "TUA_RID_TEAM")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Team.class)
	private Team teamRid;

	@JoinColumn(name = "TUA_RID_USER")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = UsersEntity.class)
	private UsersEntity userRid;

	@Column(name = "TUA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "TUA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "TUA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "TUA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "TUA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "TUA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "TUA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "TUA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "TUA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "TUA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(TeamUserAssoc source) {
		this.configurationRid = source.getConfigurationRid();
		this.teamRid = source.getTeamRid();
		this.userRid = source.getUserRid();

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
		return this.getTeamUserRid();
	}

	@Override
	public TeamUserAssoc createNewInstance() {
		TeamUserAssoc newInstance = new TeamUserAssoc();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setTeamUserRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
