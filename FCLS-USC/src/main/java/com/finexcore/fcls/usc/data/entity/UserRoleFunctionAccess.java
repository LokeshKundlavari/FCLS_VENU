//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserRoleFunctionAccess				      //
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
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_USER_ROLE_FUNCTIONS_ACCESS")
public class UserRoleFunctionAccess implements Serializable, GenericEntity<UserRoleFunctionAccess> {

	private static final long serialVersionUID = -2920860268313302194L;

	@Id
	@Column(name = "URF_RID_FUNCTION_ACCESS", length = 25)
	private String ridFunctionAccess;

	@Column(name = "URF_RID_CONFIGURATION", length = 25)
	private String configurationRid;
	
	@Column(name = "URF_CDE_ACCESS_OWNER_TYPE", length = 10)
	private String accessOwnerType;
	
	@Column(name = "URF_RID_OWNER", length = 25)
	private String ridOwner;
	
	// XXX reminder:
	// columnDefinition ="VARCHAR(MAX)" remove this while working with oracle
	// uncomment the @Lob when working with MSSQL
	@Lob
	@Column(name = "URF_TXT_ACCESS")//, columnDefinition ="VARCHAR(MAX)"
	private String accessString;
	
	@Column(name = "URF_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "URF_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "URF_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "URF_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "URF_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "URF_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@UpdateTimestamp
	@Column(name = "URF_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "URF_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "URF_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "URF_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;
	
	

	@Override
	public void update(UserRoleFunctionAccess source) {
		
		this.configurationRid=source.getConfigurationRid();
		this.accessOwnerType=source.getAccessOwnerType();
		this.ridOwner=source.getRidOwner();
		this.accessString=source.getAccessString();
		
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
		return this.getRidFunctionAccess();
	}

	@Override
	public UserRoleFunctionAccess createNewInstance() {
		UserRoleFunctionAccess newInstance = new UserRoleFunctionAccess();
		String rid = UniqueIDGenerator.generateID("001", "USF");
		newInstance.setRidFunctionAccess(rid);
		newInstance.update(this);
		return newInstance;
	}

}
