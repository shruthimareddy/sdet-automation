package com.cognizant.elementrepository;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ProfilePage {

	private WebDriver driver;
	private WebDriverWait wait;

	public ProfilePage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//h1[normalize-space()='My Profile']")
	private WebElement profileHeading;

	@FindBy(id = "profile-card")
	private WebElement profileCard;

	@FindBy(id = "profile-phone-view")
	private WebElement phoneNumberView;

	@FindBy(id = "profile-phone-edit-btn")
	private WebElement phoneEditButton;

	@FindBy(id = "profile-phone-input")
	private WebElement phoneInput;

	@FindBy(id = "profile-phone-save-btn")
	private WebElement phoneSaveButton;

	@FindBy(id = "profile-phone-cancel-btn")
	private WebElement phoneCancelButton;

	@FindBy(id = "profile-phone-error")
	private WebElement phoneError;

	@FindBy(id = "profile-delete-btn")
	private WebElement deleteMyAccountButton;

	@FindBy(id = "profile-delete-confirm-btn")
	private WebElement confirmDeleteButton;

	@FindBy(id = "profile-delete-cancel-btn")
	private WebElement cancelDeleteButton;

	public void waitUntilLoaded() {
		wait.until(ExpectedConditions.visibilityOf(profileCard));
	}

	public boolean isProfilePageDisplayed() {
		return profileHeading.isDisplayed() && profileCard.isDisplayed();
	}

	public WebElement getPhoneEditButton() {
		return phoneEditButton;
	}

	public WebElement getPhoneInput() {
		return phoneInput;
	}

	public WebElement getPhoneSaveButton() {
		return phoneSaveButton;
	}

	public WebElement getDeleteMyAccountButton() {
		return deleteMyAccountButton;
	}

	public String getDisplayedPhoneNumber() {
		return phoneNumberView.getText().replace("Edit", "").trim();
	}

	public void clickEditPhoneNumber() {
		wait.until(ExpectedConditions.elementToBeClickable(phoneEditButton)).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("profile-phone-input")));
		PageFactory.initElements(driver, this);
	}

	public void enterInvalidPhoneNumber(String phoneNumber) {
		clearAndType(phoneInput, phoneNumber);
	}

	public void savePhoneNumber() {
		phoneSaveButton.click();
	}

	public String getPhoneErrorText() {
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("profile-phone-error")));
		return phoneError.getText();
	}

	public void cancelPhoneEdit() {
		phoneCancelButton.click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("profile-phone-view")));
		PageFactory.initElements(driver, this);
	}

	public void clickDeleteMyAccount() {
		wait.until(ExpectedConditions.elementToBeClickable(deleteMyAccountButton)).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("profile-delete-confirm-btn")));
		PageFactory.initElements(driver, this);
	}

	public boolean isDeleteConfirmationDisplayed() {
		return confirmDeleteButton.isDisplayed() && cancelDeleteButton.isDisplayed();
	}

	public void cancelDeleteAccount() {
		cancelDeleteButton.click();
		wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("profile-delete-confirm-btn")));
		PageFactory.initElements(driver, this);
	}

	public boolean isDeleteConfirmationClosed() {
		return driver.findElements(By.id("profile-delete-confirm-btn")).isEmpty();
	}

	public LoginPage confirmAndDeleteAccount() {
		confirmDeleteButton.click();
		wait.until(ExpectedConditions.urlContains("/login"));
		return new LoginPage(driver);
	}

	public void clearAndType(WebElement element, String value) {
		scrollToElement(element);
		((JavascriptExecutor) driver).executeScript(
				"arguments[0].value = arguments[1];" +
				"arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
				"arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
				element,
				value
		);
	}

	private void scrollToElement(WebElement element) {
		((JavascriptExecutor) driver).executeScript(
				"arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});",
				element
		);
	}
}

