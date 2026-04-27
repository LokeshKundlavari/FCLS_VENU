//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserDepartmentAssoc						  //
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
@Table(name = "TLS_USER_DEPARTMENT_ASSOC")
public class UserDepartmentAssoc implements Serializable, GenericEntity<UserDepartmentAssoc> {

	private static final long serialVersionUID = -7091406670648135054L;

	@Transient
	private String busObjectCode = "UDA";

	@Id
	@Column(name = "UDA_RID_USER_DEPT", length = 25)
	private String userDepartmentRid;

	@Column(name = "UDA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JoinColumn(name = "UDA_RID_USER")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = UsersEntity.class)
	private UsersEntity userRid;

	@JoinColumn(name = "UDA_RID_DEPT")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Department.class)
	private Department departmentRid;

	@Column(name = "UDA_IND_MAIN_DEPT", length = 1)
	private String isMainDepartment;

//	@Column(name = "UDA_IND_BEHALF_DEPT", length = 1)
//	private String isBehalfOfDepartment="N";

	@Column(name = "UDA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "UDA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "UDA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "UDA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "UDA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "UDA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "UDA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "UDA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "UDA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "UDA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(UserDepartmentAssoc source) {
		this.configurationRid = source.getConfigurationRid();
		this.userRid = source.getUserRid();
		this.departmentRid = source.getDepartmentRid();
		this.isMainDepartment = source.getIsMainDepartment();
//		this.isBehalfOfDepartment = source.getIsBehalfOfDepartment();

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
		return this.getUserDepartmentRid();
	}

	@Override
	public UserDepartmentAssoc createNewInstance() {
		UserDepartmentAssoc newInstance = new UserDepartmentAssoc();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setUserDepartmentRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
