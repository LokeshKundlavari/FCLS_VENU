//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UsersUserRoleAssoc					  	  //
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
import org.hibernate.annotations.UpdateTimestamp;

import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import com.finexcore.fcls.usc.data.model.GenericEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_USERS_USER_ROLES_ASSOC")
public class UsersUserRoleAssoc implements Serializable, GenericEntity<UsersUserRoleAssoc> {

	private static final long serialVersionUID = -308496392160944198L;

	@Id
	@Column(name = "URA_RID_USER_ROLES_ASSOC", length = 25)
	private String usersUserRoleRid;

	@Column(name = "URA_RID_CONFIGURATION", length = 25)
	private String ridConfiguration;

	@JoinColumn(name = "URA_RID_USER")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = UsersEntity.class)
	private UsersEntity userRid;

	@JoinColumn(name = "URA_RID_ROLE")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = UserRole.class)
	private UserRole userRoleRid;

	@Column(name = "URA_IND_MAIN_ROLE", length = 1)
	private String isMainUserRole;

//	@Column(name = "URA_IND_SECOND_ROLE", length = 1)
//	private String isSecondUserRole="N";

	@Column(name = "URA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "URA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "URA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "URA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "URA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "URA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@UpdateTimestamp
	@Column(name = "URA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "URA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "URA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "URA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(UsersUserRoleAssoc source) {

		this.ridConfiguration = source.getRidConfiguration();
		this.userRid = source.getUserRid();
		this.userRoleRid = source.getUserRoleRid();
		this.isMainUserRole=source.getIsMainUserRole();
//		this.isSecondUserRole=source.getIsSecondUserRole();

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
		return this.getUsersUserRoleRid();
	}

	@Override
	public UsersUserRoleAssoc createNewInstance() {
		UsersUserRoleAssoc newInstance = new UsersUserRoleAssoc();
		String rid = UniqueIDGenerator.generateID("001", "URA");
		newInstance.setUsersUserRoleRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
