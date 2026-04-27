//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserTableFilter					          //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 22 Jan 2024                                 //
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

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_USER_TABLE_FILTERS")
public class UserTableFilter implements Serializable, GenericEntity<UserTableFilter> {

	private static final long serialVersionUID = 8619858919178386747L;

	@Transient
	private String busObjectCode = "UTF";

	@Id
	@Column(name = "UTF_RID_USER_TABLE_FILTER", length = 25)
	private String userTableFilterRid;

	@Column(name = "UTF_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "UTF_RID_MODULE", length = 25)
	private String moduleRid;

	@Column(name = "UTF_RID_SUB_MODULE", length = 25)
	private String subModuleRid;

	@Column(name = "UTF_RID_USER", length = 25)
	private String userRid;

	@Column(name = "UTF_CDE_FILTER", length = 10)
	private String filterCode;

	@Column(name = "UTF_NME_FILTER", length = 256)
	private String filterName;

	@Column(name = "UTF_DSC_FILTER", length = 1024)
	private String filterDescription;

	@Column(name = "UTF_CDE_FILTER_CATEGORY", length = 10)
	private String filterCategory; // ONLYME , EVERYONE , SELECTDUSR,PLFRMDFULT

	@Column(name = "UTF_IND_DEAFULT", length = 1)
	private String isDefault;

	@Column(name = "UTF_IND_FAVOURITE", length = 1)
	private String isFavourite;
	
	@Column(name = "UTF_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "UTF_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "UTF_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "UTF_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "UTF_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "UTF_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "UTF_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@UpdateTimestamp
	@Column(name = "UTF_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "UTF_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "UTF_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "UTF_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(UserTableFilter source) {

		this.configurationRid = source.getConfigurationRid();
		this.moduleRid = source.getModuleRid();
		this.subModuleRid = source.getSubModuleRid();
		this.userRid = source.getUserRid();
		this.filterCode = source.getFilterCode();
		this.filterName = source.getFilterName();
		this.filterDescription = source.getFilterDescription();
		this.filterCategory = source.getFilterCategory();
		this.isDefault = source.getIsDefault();
		this.isFavourite = source.getIsFavourite();
		this.isActive=source.getIsActive();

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

	@JsonIgnore
	@Override
	public String getId() {
		return this.getUserTableFilterRid();
	}

	@Override
	public UserTableFilter createNewInstance() {
		UserTableFilter newInstance = new UserTableFilter();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setUserTableFilterRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
