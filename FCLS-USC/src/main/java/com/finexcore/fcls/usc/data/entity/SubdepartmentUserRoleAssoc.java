//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : SubdepartmentUserRoleAssoc				  //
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
@Table(name = "TLS_SUBDEPT_USER_ROLE_ASSOC")
public class SubdepartmentUserRoleAssoc implements Serializable, GenericEntity<SubdepartmentUserRoleAssoc> {

	private static final long serialVersionUID = 3729429571837924742L;

	@Transient
	private String busObjectCode = "SRA";

	@Id
	@Column(name = "SRA_RID_SUBDEPT_USER_ROLE_ASSOC", length = 25)
	private String subDepartmentUserRoleRid;

	@Column(name = "SRA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JoinColumn(name = "SRA_RID_SUBDEPT")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = SubDepartment.class)
	private SubDepartment subDepartmentRid;

	@JoinColumn(name = "SRA_RID_USER_ROLE")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = UserRole.class)
	private UserRole userRoleRid;

	@Column(name = "SRA_IND_MAIN_ROLE", length = 1)
	private String isMainUserRole;

//	@Column(name = "SRA_IND_SECOND_ROLE", length = 1)
//	private String isSecondUserRole="N";

	@Column(name = "SRA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "SRA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "SRA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "SRA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "SRA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "SRA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "SRA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "SRA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "SRA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "SRA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(SubdepartmentUserRoleAssoc source) {

		this.configurationRid = source.getConfigurationRid();
		this.subDepartmentRid = source.getSubDepartmentRid();
		this.userRoleRid = source.getUserRoleRid();
		this.isMainUserRole = source.getIsMainUserRole();
//		this.isSecondUserRole = source.getIsSecondUserRole();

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
		return this.getSubDepartmentUserRoleRid();
	}

	@Override
	public SubdepartmentUserRoleAssoc createNewInstance() {
		SubdepartmentUserRoleAssoc newInstance = new SubdepartmentUserRoleAssoc();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setSubDepartmentUserRoleRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
