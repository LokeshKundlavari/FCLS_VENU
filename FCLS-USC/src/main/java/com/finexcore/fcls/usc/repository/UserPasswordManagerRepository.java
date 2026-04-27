//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserPasswordManagerRepository				  //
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

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.UserPasswordManagerEntity;
import com.finexcore.fcls.usc.data.entity.UsersEntity;

@Repository
public interface UserPasswordManagerRepository extends GenericRepository<UserPasswordManagerEntity> {
//    Optional<UserPasswordManagerEntity> findByUserRid(String userRid);
    
    UserPasswordManagerEntity findByUserRidAndIsActive(UsersEntity userRid,String value);
    List<UserPasswordManagerEntity> findTopNByUserRidOrderByDateChangeDesc(UsersEntity userId,Pageable pageable);
    List<UserPasswordManagerEntity> findByUserRidAndIsActiveOrderByDateChangeDesc(UsersEntity userId,String value);

}
