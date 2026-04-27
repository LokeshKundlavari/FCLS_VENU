//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : TeamSubdepartmentAssoc					  //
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
@Table(name = "TLS_TEAM_SUBDEPT_ASSOC")
public class TeamSubdepartmentAssoc implements Serializable, GenericEntity<TeamSubdepartmentAssoc> {

	private static final long serialVersionUID = 6496949233377956922L;

	@Transient
	private String busObjectCode = "TSA";

	@Id
	@Column(name = "TSA_RID_TEAM_SUBDEPT", length = 25)
	private String teamSubdepartmentRid;

	@Column(name = "TSA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JoinColumn(name = "TSA_RID_TEAM")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Team.class)
	private Team teamRid;

	@JoinColumn(name = "TSA_RID_SUBDEPT")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = SubDepartment.class)
	private SubDepartment subDepartmentRid;

	@Column(name = "TSA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "TSA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "TSA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "TSA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "TSA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "TSA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "TSA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "TSA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "TSA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "TSA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(TeamSubdepartmentAssoc source) {

		this.configurationRid = source.getConfigurationRid();
		this.teamRid = source.getTeamRid();
		this.subDepartmentRid = source.getSubDepartmentRid();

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
		return this.getTeamSubdepartmentRid();
	}

	@Override
	public TeamSubdepartmentAssoc createNewInstance() {
		TeamSubdepartmentAssoc newInstance = new TeamSubdepartmentAssoc();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setTeamSubdepartmentRid(rid);
		newInstance.update(this);
		return newInstance;
	}
}
