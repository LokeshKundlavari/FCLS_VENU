//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : DepartmentUserRoleAssoc				      //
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
@Table(name = "TLS_DEPARTMENT_USER_ROLE_ASSOC")
public class DepartmentUserRoleAssoc implements Serializable, GenericEntity<DepartmentUserRoleAssoc> {

	private static final long serialVersionUID = -5148638241387654981L;

	@Transient
	private String busObjectCode = "DRA";

	@Id
	@Column(name = "DRA_RID_DEPT_USER_ROLE_ASSOC", length = 25)
	private String departmentUserRoleRid;

	@Column(name = "DRA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JoinColumn(name = "DRA_RID_DEPARTMENT")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Department.class)
	private Department departmentRid;

	@JoinColumn(name = "DRA_RID_USER_ROLE")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = UserRole.class)
	private UserRole userRoleRid;

	@Column(name = "DRA_IND_MAIN_ROLE", length = 1)
	private String isMainUserRole;

//	@Column(name = "DRA_IND_SECOND_ROLE", length = 1)
//	private String isSecondUserRole="N";

	@Column(name = "DRA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "DRA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "DRA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "DRA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "DRA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "DRA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "DRA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "DRA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "DRA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "DRA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(DepartmentUserRoleAssoc source) {
		this.configurationRid = source.getConfigurationRid();
		this.departmentRid = source.getDepartmentRid();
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
		return this.getDepartmentUserRoleRid();
	}

	@Override
	public DepartmentUserRoleAssoc createNewInstance() {
		DepartmentUserRoleAssoc newInstance = new DepartmentUserRoleAssoc();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setDepartmentUserRoleRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
