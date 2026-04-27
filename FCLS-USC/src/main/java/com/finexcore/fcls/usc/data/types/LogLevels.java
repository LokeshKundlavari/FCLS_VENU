package com.finexcore.fcls.usc.data.types;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LogLevels {
	
	INFO("INFO", "INFO level logs"),
	DEBUG("DEBUG", "DEBUG level logs"),
	ERROR("ERROR", "ERROR level logs"),
	FATAL("FATAL", "FATAL level logs"),
	TRACE("TRACE", "TRACE level logs"),
	WARN("WARN", "WARN level logs");
	
	private String code;
	private String desc;
	
	public static List<String> getCodeList() {
        List<String> codeList = new ArrayList<>();
        for (LogLevels level : LogLevels.values()) {
            codeList.add(level.code);
        }
        return codeList;
    }
}
