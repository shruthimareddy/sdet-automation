package com.cognizant.elementrepository;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.cognizant.base.BaseClass;

public class HomePage extends BaseClass {

	private WebDriver driver;
	private WebDriverWait wait;

	public HomePage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		PageFactory.initElements(driver, this);
	}

	@FindBy(id="nav-avatar")
	private WebElement profileIcon;

	@FindBy(id="nav-logout-btn")
	private WebElement logoutButton;

	@FindBy(id = "nav-forum-link")
	private WebElement forumButton;

	@FindBy(id="nav-profile-btn")
	private WebElement profileButton;

	@FindBy(id="app-navbar")
	private WebElement navBar;

	public WebElement getForumButton() {
		return this.forumButton;
	}

	public WebElement getProfileIcon() {
		return this.profileIcon;
	}

	public WebElement getProfileButton() {
		return this.profileButton;
	}

	public boolean isHomePageDisplayed() {
		return navBar.isDisplayed();
	}

	public ForumPage openForumPage() {
		wait.until(ExpectedConditions.elementToBeClickable(forumButton)).click();
		ForumPage forumPage = new ForumPage(driver);
		forumPage.waitUntilLoaded();
		return forumPage;
	}

	public ProfilePage openUserProfilePage() {
		wait.until(ExpectedConditions.elementToBeClickable(profileIcon)).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("nav-user-menu")));
		wait.until(ExpectedConditions.elementToBeClickable(profileButton)).click();
		ProfilePage profilePage = new ProfilePage(driver);
		profilePage.waitUntilLoaded();
		return profilePage;
	}

	public void logout() {
		wait.until(ExpectedConditions.elementToBeClickable(profileIcon)).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("nav-user-menu")));
		wait.until(ExpectedConditions.elementToBeClickable(logoutButton)).click();
	}
}

