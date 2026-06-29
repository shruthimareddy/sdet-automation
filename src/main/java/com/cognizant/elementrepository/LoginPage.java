package com.cognizant.elementrepository;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage{

	public WebDriver driver;
	public WebDriverWait wait;

	public LoginPage(WebDriver driver) {
		PageFactory.initElements(driver, this);
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	}

	@FindBy(id="login-page")
	private WebElement loginPage;

	@FindBy(id="login-email")
	private WebElement emailTextField;

	@FindBy(id="login-password")
	private WebElement passwordTextField;

	@FindBy(id="login-submit-btn")
	private WebElement submitButton;

	public WebElement getEmailTextField() {
		return this.emailTextField;
	}

	public WebElement getPasswordTextField() {
		return this.passwordTextField;
	}

	public boolean isLoginPageDisplayed() {
		return loginPage.isDisplayed();
	}

	public HomePage login(String username, String password) {
		wait.until(ExpectedConditions.visibilityOf(emailTextField));
		emailTextField.clear();
		emailTextField.sendKeys(username);
		passwordTextField.clear();
		passwordTextField.sendKeys(password);

		submitButton.click();
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		wait.until(ExpectedConditions.visibilityOfElementLocated(org.openqa.selenium.By.id("app-navbar")));
		return new HomePage(driver);

	}




}

