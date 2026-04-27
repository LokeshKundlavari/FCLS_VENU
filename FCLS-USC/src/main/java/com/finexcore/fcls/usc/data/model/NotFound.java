/**
 * 
 */
package com.finexcore.fcls.usc.data.model;

import lombok.*;

/**
 * 
 */
//@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotFound extends Exception {

	private static final long serialVersionUID = 1L;
	private String id;

}
