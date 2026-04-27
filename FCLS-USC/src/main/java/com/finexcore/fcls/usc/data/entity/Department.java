//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : Department			                      //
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
@Table(name = "TLS_DEPARTMENTS")
public class Department implements Serializable, GenericEntity<Department> {

	private static final long serialVersionUID = 4625952598306038436L;

	@Transient
	private String busObjectCode = "DEP";

	@Id
	@Column(name = "DEP_RID_DEPARTMENT", length = 25)
	private String departmentRid;

	@Column(name = "DEP_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JoinColumn(name = "DEP_RID_BANK")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Bank.class)
	private Bank bankRid;

	@Column(name = "DEP_CDE_DEPARTMENT", length = 10)
	private String departmentCode;

	@Column(name = "DEP_NME_DEPARTMENT", length = 256)
	private String departmentName;

	@Column(name = "DEP_DSC_DEPARTMENT", length = 1024)
	private String departmentDescription;

	@Column(name = "DEP_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "DEP_CDE_MAIN_STATUS", length = 5)
	private String mainStatus;

	@Column(name = "DEP_CDE_SUB_STATUS", length = 5)
	private String subStatus;

	@Column(name = "DEP_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "DEP_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "DEP_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "DEP_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "DEP_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "DEP_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "DEP_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "DEP_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "DEP_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "DEP_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(Department source) {

		this.configurationRid = source.getConfigurationRid();
		this.bankRid = source.getBankRid();
		this.departmentCode = source.getDepartmentCode();
		this.departmentName = source.getDepartmentName();
		this.departmentDescription = source.getDepartmentDescription();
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
		return this.getDepartmentRid();
	}

	@Override
	public Department createNewInstance() {
		Department newInstance = new Department();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setDepartmentRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
