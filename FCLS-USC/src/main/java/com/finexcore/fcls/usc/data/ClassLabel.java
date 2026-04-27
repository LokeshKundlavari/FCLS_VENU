package com.finexcore.fcls.usc.data;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.ElementType;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ClassLabel {

	String businessObject() default "";
	String code() default "";
	String description() default "";
	ClassLabelType type();

}
