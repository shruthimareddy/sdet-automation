package com.cognizant.util;

public interface FrameworkConstants {
	
	String PROPERTYFILE_PATH = System.getProperty("user.dir")+
			"/src/test/resources/ConfigProperty/config.properties";
	
	String SCREENSHOT_PATH= System.getProperty("user.dir") + "/Errorshots";
	
	String EXCEL_PATH= System.getProperty("user.dir") + "/src/test/resources/TestData/TestData.xlsx";

	
	
	int IMPLICIT_WAIT=15;
	int IMPLICIT_TIMEOUT=15;
	int EXPLICIT_TIMEOUT=15;
	
}
