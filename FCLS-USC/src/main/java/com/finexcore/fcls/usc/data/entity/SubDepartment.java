//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : SubDepartment								  //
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

@Entity
@Data
@Table(name = "TLS_SUB_DEPARTMENTS")
public class SubDepartment implements Serializable, GenericEntity<SubDepartment> {

	private static final long serialVersionUID = 3042755377220098059L;

	@Transient
	private String busObjectCode = "SBD";

	@Id
	@Column(name = "SBD_RID_SUB_DEPARTMENT", length = 25)
	private String subDepartmentRid;

	@Column(name = "SBD_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "SBD_CDE_SUB_DEPARTMENT", length = 10)
	private String subDepartmentCode;

	@Column(name = "SBD_NME_SUB_DEPARTMENT", length = 256)
	private String subDepartmentName;

	@Column(name = "SBD_DSC_SUB_DEPARTMENT", length = 1024)
	private String subDepartmentDescription;

	@Column(name = "SBD_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "SBD_CDE_MAIN_STATUS", length = 5)
	private String mainStatus;

	@Column(name = "SBD_CDE_SUB_STATUS", length = 5)
	private String subStatus;

	@Column(name = "SBD_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "SBD_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "SBD_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "SBD_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "SBD_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "SBD_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "SBD_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "SBD_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "SBD_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "SBD_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(SubDepartment source) {
		this.configurationRid = source.getConfigurationRid();
		this.subDepartmentCode = source.getSubDepartmentCode();
		this.subDepartmentName = source.getSubDepartmentName();
		this.subDepartmentDescription = source.getSubDepartmentDescription();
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
		return this.getSubDepartmentRid();
	}

	@Override
	public SubDepartment createNewInstance() {
		SubDepartment newInstance = new SubDepartment();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setSubDepartmentRid(rid);
		newInstance.update(this);
		return newInstance;

	}

}
