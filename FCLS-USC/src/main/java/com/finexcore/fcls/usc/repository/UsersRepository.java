//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UsersRepository							  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.UsersEntity;

@Repository
public interface UsersRepository extends GenericRepository<UsersEntity> {

	UsersEntity findByUserId(String userId);

	UsersEntity findByUserRid(String userRid);

	List<UsersEntity> findByIsActive(String value);

	List<UsersEntity> findByIsUserLocked(String value);

	List<UsersEntity> findByUserFirstName(String userFirstName);

	//List<UsersEntity> findByUserLastName(String userLastName);

	@Query("SELECT u.userId, u.userRid FROM UsersEntity u")
	List<Object[]> findUserIdAndUserRid();
	
	List<UsersEntity> findByUserEmail(String emailId);
	
	@Query("SELECT u.userFirstName,u.userMiddleName,u.userLastName FROM UsersEntity u WHERE u.userRid = ?1")
	Object[] findNameByUserRid(String userRid);

	@Query(value = "SELECT USE_IND_UI_USER FROM TLS_USERS  WHERE use_cde_user_id = ?1", nativeQuery = true)
	String findUserIndicatorByUserId(String userId);
}
