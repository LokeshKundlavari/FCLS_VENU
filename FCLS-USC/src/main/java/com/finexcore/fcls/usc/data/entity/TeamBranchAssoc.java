//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : TeamBranchAssoc							  //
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
@Table(name = "TLS_TEAM_BRANCH_ASSOC")
public class TeamBranchAssoc implements Serializable, GenericEntity<TeamBranchAssoc> {

	private static final long serialVersionUID = -5265461476886654874L;

	@Transient
	private String busObjectCode = "TBA";

	@Id
	@Column(name = "TBA_RID_TEAM_BRANCH", length = 25)
	private String teamBranchRid;

	@Column(name = "TBA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JoinColumn(name = "TBA_RID_TEAM")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Team.class)
	private Team teamRid;

	@JoinColumn(name = "TBA_RID_BRANCH")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Branch.class)
	private Branch branchRid;

	@Column(name = "TBA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "TBA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "TBA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "TBA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "TBA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "TBA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "TBA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "TBA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "TBA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "TBA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(TeamBranchAssoc source) {

		this.configurationRid = source.getConfigurationRid();
		this.teamRid = source.getTeamRid();
		this.branchRid = source.getBranchRid();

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
		return this.getTeamBranchRid();
	}

	@Override
	public TeamBranchAssoc createNewInstance() {
		TeamBranchAssoc newInstance = new TeamBranchAssoc();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setTeamBranchRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
