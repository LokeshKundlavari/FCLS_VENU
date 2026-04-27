//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : FilterCondition					          //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 22 Jan 2024                                 //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   :  ?                                          //
//		Description                     : Declaration of objects to validate the table//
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
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_FILTER_CONDITION")
public class FilterCondition implements Serializable, GenericEntity<FilterCondition> {

	private static final long serialVersionUID = -504702612313321146L;

	@Transient
	private String busObjectCode = "FIC";

	@Id
	@Column(name = "FIC_RID_FILTER_CONDITION", length = 25)
	private String filterConditionRid;

	@Column(name = "FIC_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JsonIgnore
	@JoinColumn(name = "FIC_RID_USER_TABLE_FILTER")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = UserTableFilter.class)
	private UserTableFilter userTableFilterRid;

	@Column(name = "FIC_TXT_FIELD_CODE", length = 50)
	private String fieldCode;

	@Column(name = "FIC_CDE_OPERATOR", length = 10)		// EQUALS , NOT EQUALS etc
	private String operator;

	@Column(name = "FIC_CDE_JOIN", length = 3)			// AND , OR
	private String join;

	@Column(name = "FIC_TXT_VALUE", length = 256)
	private String value;

	@Column(name = "FIC_INT_SEQUENCE", length = 2)
	private String sequence;

	@Column(name = "FIC_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "FIC_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "FIC_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "FIC_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "FIC_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "FIC_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@UpdateTimestamp
	@Column(name = "FIC_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "FIC_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "FIC_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "FIC_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(FilterCondition source) {

		this.configurationRid = source.getConfigurationRid();
		this.userTableFilterRid = source.getUserTableFilterRid();
		this.fieldCode = source.getFieldCode();
		this.operator = source.getOperator();
		this.join = source.getJoin();
		this.value = source.getValue();
		this.sequence = source.getSequence();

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
		return this.getFilterConditionRid();
	}

	@Override
	public FilterCondition createNewInstance() {
		FilterCondition newInstance = new FilterCondition();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setFilterConditionRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
