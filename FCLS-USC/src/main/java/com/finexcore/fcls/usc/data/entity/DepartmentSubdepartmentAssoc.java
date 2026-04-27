//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : DepartmentSubdepartmentAssoc			      //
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
@Table(name = "TLS_DEPART_SUBDEPT_ASSOC")
public class DepartmentSubdepartmentAssoc implements Serializable, GenericEntity<DepartmentSubdepartmentAssoc> {

	private static final long serialVersionUID = 7305524051108603982L;

	@Transient
	private String busObjectCode = "DSA";

	@Id
	@Column(name = "DSA_RID_DEPART_SUBDEPT", length = 25)
	private String departmentSubdepartmentRid;

	@Column(name = "DSA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JoinColumn(name = "DSA_RID_DEPARTMENT")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Department.class)
	private Department departmentRid;

	@JoinColumn(name = "DSA_RID_SUB_DEPARTMENT")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = SubDepartment.class)
	private SubDepartment subDepartmentRid;

	@Column(name = "DSA_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "DSA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "DSA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "DSA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "DSA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "DSA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "DSA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "DSA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "DSA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "DSA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "DSA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(DepartmentSubdepartmentAssoc source) {

		this.configurationRid = source.getConfigurationRid();
		this.departmentRid = source.getDepartmentRid();
		this.subDepartmentRid = source.getSubDepartmentRid();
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
		return this.getDepartmentSubdepartmentRid();
	}

	@Override
	public DepartmentSubdepartmentAssoc createNewInstance() {
		DepartmentSubdepartmentAssoc newInstance = new DepartmentSubdepartmentAssoc();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setDepartmentSubdepartmentRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
