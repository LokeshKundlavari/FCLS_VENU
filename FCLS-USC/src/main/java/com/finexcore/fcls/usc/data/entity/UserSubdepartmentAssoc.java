//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserSubdepartmentAssoc					  //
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
@Table(name = "TLS_USER_SUBDEPT_ASSOC")
public class UserSubdepartmentAssoc implements Serializable, GenericEntity<UserSubdepartmentAssoc> {

	private static final long serialVersionUID = 1389071785877108976L;

	@Transient
	private String busObjectCode = "USA";

	@Id
	@Column(name = "USA_RID_USER_SUBDEPT", length = 25)
	private String userSubdepartmentRid;

	@Column(name = "USA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JoinColumn(name = "USA_RID_USER")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = UsersEntity.class)
	private UsersEntity userRid;

	@JoinColumn(name = "USA_RID_SUBDEPT")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = SubDepartment.class)
	private SubDepartment subDepartmentRid;

	@Column(name = "USA_IND_MAIN_SUBDEPT", length = 1)
	private String isMainSubDepartment;

//	@Column(name = "USA_IND_BEHALF_SUBDEPT", length = 1)
//	private String isBehalfOfSubDepartment="N";

	@Column(name = "USA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "USA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "USA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "USA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "USA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "USA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "USA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "USA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "USA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "USA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(UserSubdepartmentAssoc source) {

		this.configurationRid = source.getConfigurationRid();
		this.userRid = source.getUserRid();
		this.subDepartmentRid = source.getSubDepartmentRid();
		this.isMainSubDepartment = source.getIsMainSubDepartment();
//		this.isBehalfOfSubDepartment = source.getIsBehalfOfSubDepartment();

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
		return this.getUserSubdepartmentRid();
	}

	@Override
	public UserSubdepartmentAssoc createNewInstance() {
		UserSubdepartmentAssoc newInstance = new UserSubdepartmentAssoc();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setUserSubdepartmentRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
