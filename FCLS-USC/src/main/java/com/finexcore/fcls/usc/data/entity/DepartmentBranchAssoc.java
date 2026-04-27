//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : DepartmentBranchAssoc			              //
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
@Table(name = "TLS_DEPART_BRANCH_ASSOC")
public class DepartmentBranchAssoc implements Serializable, GenericEntity<DepartmentBranchAssoc> {

	private static final long serialVersionUID = -273921281349342056L;

	@Transient
	private String busObjectCode = "DBA";

	@Id
	@Column(name = "DBA_RID_DEPARTMENT_BRANCH", length = 25)
	private String departmentBranchRid;

	@Column(name = "DBA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JoinColumn(name = "DBA_RID_BRANCH")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Branch.class)
	private Branch branchRid;

	@JoinColumn(name = "DBA_RID_DEPARTMENT")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Department.class)
	private Department departmentRid;

	@Column(name = "DBA_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "DBA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "DBA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "DBA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "DBA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "DBA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "DBA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "DBA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "DBA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "DBA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "DBA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(DepartmentBranchAssoc source) {

		this.configurationRid = source.getConfigurationRid();
		this.branchRid = source.getBranchRid();
		this.departmentRid = source.getDepartmentRid();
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
		this.updateIP=source.getUpdateIP();

	}

	@Override
	public String getId() {
		return this.getDepartmentBranchRid();
	}

	@Override
	public DepartmentBranchAssoc createNewInstance() {
		DepartmentBranchAssoc newInstance = new DepartmentBranchAssoc();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setDepartmentBranchRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
