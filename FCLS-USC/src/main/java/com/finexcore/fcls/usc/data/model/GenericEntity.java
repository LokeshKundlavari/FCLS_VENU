/**
 * 
 */
package com.finexcore.fcls.usc.data.model;

/**
 * 
 */
public interface GenericEntity<T>
{
	// update current instance with provided data
	void update(T source);

	String getId();

	// based on current data create new instance with new id
	T createNewInstance();

	// based on current data create new instance with new id
	// T findById(String id);

}
