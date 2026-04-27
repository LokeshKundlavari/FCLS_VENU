package com.finexcore.fcls.usc.data;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Label
{
	String value() default "";
	String code() default "";
	AttributeType type() default AttributeType.Nullable;
}
