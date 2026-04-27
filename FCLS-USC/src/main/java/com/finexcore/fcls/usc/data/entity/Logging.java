//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : Logging.java                         	      //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Lakshit Sharm                               //
//		Written on                      : 24April2024                                 //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Declaration of objects to validate the table//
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
@Table(name = "TLS_LOGGING")
public class Logging implements Serializable, GenericEntity<Logging> {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	@Transient
	private String busObjectCode = "LOG";

	@Id
	@Column(name = "LOG_RID_LOGGING", length = 25)
	private String loggingRid;
	
	@Column(name = "LOG_RID_MODULE", length = 25)
	private String moduleRid;
	
	@Column(name = "LOG_CDE_LOG_LEVEL", length = 25)
	private String logLevelCode;
	
	@Column(name = "LOG_IND_ACTIVE", length = 25)
	private String active;
	

	@Column(name = "LOG_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "LOG_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "LOG_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "LOG_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "LOG_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "LOG_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "LOG_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "LOG_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "LOG_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "LOG_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(Logging source) {
		// TODO Auto-generated method stub
		this.moduleRid = source.getModuleRid();
		this.logLevelCode = source.getLogLevelCode();
		this.active=source.getActive();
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
		return this.getLoggingRid();
	}

	@Override
	public Logging createNewInstance() {
		// TODO Auto-generated method stub
		Logging newInstance = new Logging();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setLoggingRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
