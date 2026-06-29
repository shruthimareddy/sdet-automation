package com.cognizant.util;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

public class ActionUtil {

	private Actions actions;

	public ActionUtil(WebDriver driver) {
		actions = new Actions(driver);
	}

	public void moveToElement(WebElement element) {
		actions.moveToElement(element).perform();
	}

	public void doubleClick(WebElement element) {
		actions.doubleClick(element).perform();
	}

	public void rightClick(WebElement element) {
		actions.contextClick(element).perform();
	}
}

