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
import lombok.Data;
@Entity
@Data
@Table(name = "TLS_LOANS")
public class Loans implements Serializable, GenericEntity<Loans> {
	/**
	 * 
	 */
	private static final long serialVersionUID = -8003305415418653989L;
	
	
	@Id
	@Column(name = "LOA_RID_LOAN", length = 25)
	private String loanRid;
	
	@Column(name = "LOA_TXT_LOAN_REFERENCE", length = 25)
	private String loanReference;
	
	@Column(name = "LOA_RID_LEGACY", length = 25)
	private String legacyRid;
	
	@Column(name = "LOA_TXT_LEGACY_REFERENCE", length = 25)
	private String legacyReference;
	
	@Column(name = "LOA_NME_DEAL", length = 256)
	private String dealName;
	
	@Column(name = "LOA_NME_FACILITY", length = 256)
	private String facilityName;
	
	@Column(name = "LOA_NME_CUSTOMER_SHORT", length = 256)
	private String customerShortName;
	
	@Column(name = "LOA_CDE_CURRENCY", length = 10)
	private String currency;
	
	@Column(name = "LOA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "LOA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "LOA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "LOA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "LOA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "LOA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "LOA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "LOA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "LOA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "LOA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(Loans source) {
		// TODO Auto-generated method stub
		this.loanReference = source.getLoanReference();
		this.legacyReference = source.getLegacyReference();
		this.legacyRid = source.getLegacyRid();
		
		this.dealName=source.getDealName();
		this.facilityName=source.getFacilityName();
		this.customerShortName=source.getCustomerShortName();
		this.currency=source.getCurrency();
		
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
		// TODO Auto-generated method stub
		return this.getLoanRid();
	}

	@Override
	public Loans createNewInstance() {
		// TODO Auto-generated method stub
		Loans newInstance = new Loans();
		String rid = UniqueIDGenerator.generateID("001", "LOA");
		newInstance.setLoanRid(rid);
		newInstance.update(this);
		return newInstance;
	}
}
