package com.cognizant.util;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Properties;

public class PropertyFileReader implements FrameworkConstants {

	public String  getValueProperty(String key) {
		String systemValue = System.getProperty(key);
		if (systemValue != null && !systemValue.isBlank()) {
			return systemValue;
		}
		FileInputStream file;
		Properties properties = null;
		try {
			file = new FileInputStream(PROPERTYFILE_PATH);
			properties=new Properties();
			properties.load(file);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return properties.getProperty(key).trim();
	}

}

