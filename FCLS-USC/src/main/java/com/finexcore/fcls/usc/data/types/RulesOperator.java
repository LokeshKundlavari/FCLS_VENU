package com.finexcore.fcls.usc.data.types;

public enum RulesOperator {

	EQ("="), LT("<"), GT(">"), LTE("<="), GTE(">="), IN("IN"), CONTS("contains"), BF("Before"), AF("After"),
	NOTEQ("!="), NOTCT("not contains"), STRTW("starts with"), ENDSW("end with"), NSTRW("not starts with"),
	NENDW("not ends with"), NOTIN("not in"), LNEQ("length"), LNNEQ("length not equals"), NOTLT("!<"), NOTGT("!>"),
	BW("BETWEEN"), NOTBW("Not Between"), REGEX("Regular Expression Match"), NOTGTE("Not greater than or equal"),
	NOTLTE("Not less than or equal to");

	private final String description;

	RulesOperator(String description) {
		this.description = description;
	}

	public String getDescription() {
		return description;
	}
}
