package com.cognizant.elementrepository;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ForumPage {

	private WebDriver driver;
	private WebDriverWait wait;

	public ForumPage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//h1[normalize-space()='Community Forum']")
	private WebElement forumHeading;

	@FindBy(id = "forum-ask-toggle-btn")
	private WebElement askQuestionButton;

	@FindBy(id = "forum-ask-card")
	private WebElement askQuestionCard;

	@FindBy(id = "forum-ask-title")
	private WebElement questionTitleTextField;

	@FindBy(id = "forum-ask-category")
	private WebElement categoryDropdown;

	@FindBy(id = "forum-ask-content")
	private WebElement questionTextArea;

	@FindBy(id = "forum-ask-submit-btn")
	private WebElement postQuestionButton;

	@FindBy(id = "forum-empty")
	private WebElement emptyForumMessage;

	public WebElement getAskQuestionButton() {
		return askQuestionButton;
	}

	public WebElement getQuestionTitleTextField() {
		return questionTitleTextField;
	}

	public WebElement getQuestionTextArea() {
		return questionTextArea;
	}

	public WebElement getPostQuestionButton() {
		return postQuestionButton;
	}

	public void waitUntilLoaded() {
		wait.until(ExpectedConditions.visibilityOf(forumHeading));
	}

	public boolean isForumPageDisplayed() {
		return forumHeading.isDisplayed();
	}

	public void clickAskQuestionButton() {
		wait.until(ExpectedConditions.elementToBeClickable(askQuestionButton)).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("forum-ask-card")));
		PageFactory.initElements(driver, this);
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

	public void selectCategory(String visibleText) {
		if (driver.findElements(By.id("forum-ask-category")).size() > 0) {
			new Select(categoryDropdown).selectByVisibleText(visibleText);
		}
	}

	public void postQuestion(String title, String category, String question) {
		if (driver.findElements(By.id("forum-ask-card")).size() == 0) {
			clickAskQuestionButton();
		}
		clearAndType(questionTitleTextField, title);
		selectCategory(category);
		clearAndType(questionTextArea, question);
		postQuestionButton.click();
		wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("forum-ask-card")));
		wait.until(ExpectedConditions.visibilityOfElementLocated(questionTitleXpath(title)));
	}

	public void filterByCategory(String categoryCode) {
		WebElement chip = wait.until(ExpectedConditions.elementToBeClickable(By.id("forum-chip-" + categoryCode)));
		chip.click();
		wait.until(ExpectedConditions.attributeContains(By.id("forum-chip-" + categoryCode), "class", "active"));
		wait.until(driver -> isFilteredListDisplayed(categoryCode));
	}

	public boolean isFilteredListDisplayed(String categoryCode) {
		if (driver.findElements(By.id("forum-empty")).size() > 0 && emptyForumMessage.isDisplayed()) {
			return emptyForumMessage.getText().contains("No questions");
		}
		List<WebElement> tags = driver.findElements(By.cssSelector(".card.post[id^='forum-post-'] .tag"));
		String expectedLabel = getCategoryLabel(categoryCode);
		return tags.size() > 0 && tags.stream().allMatch(tag -> tag.getText().trim().equalsIgnoreCase(expectedLabel));
	}

	public boolean isQuestionDisplayed(String title) {
		return driver.findElements(questionTitleXpath(title)).size() > 0;
	}

	public void ensureOneQuestionIsPresent() {
		if (driver.findElements(By.cssSelector(".card.post[id^='forum-post-']")).isEmpty()) {
			postQuestion("Automation Seed Question " + System.currentTimeMillis(), "General",
					"This question is created by automation so answer tests have data.");
		}
	}

	public void openFirstQuestionReplies() {
		wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(By.cssSelector(".card.post[id^='forum-post-']"), 0));
		WebElement firstPost = driver.findElements(By.cssSelector(".card.post[id^='forum-post-']")).get(0);
		String postId = firstPost.getAttribute("id").replace("forum-post-", "");
		if (driver.findElements(By.id("forum-comments-" + postId)).size() == 0) {
			firstPost.findElement(By.cssSelector(".replies-toggle")).click();
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("forum-comments-" + postId)));
		}
	}

	public int getFirstQuestionReplyCount() {
		wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(By.cssSelector(".card.post[id^='forum-post-']"), 0));
		WebElement firstPost = driver.findElements(By.cssSelector(".card.post[id^='forum-post-']")).get(0);
		String replyText = firstPost.findElement(By.cssSelector(".replies-toggle")).getText();
		return extractReplyCount(replyText);
	}

	public int getReplyCountForQuestion(String title) {
		WebElement questionCard = getQuestionCardByTitle(title);
		String replyText = questionCard.findElement(By.cssSelector(".replies-toggle")).getText();
		return extractReplyCount(replyText);
	}

	public void replyToFirstQuestion(String answer) {
		openFirstQuestionReplies();
		WebElement firstPost = driver.findElements(By.cssSelector(".card.post[id^='forum-post-']")).get(0);
		String postId = firstPost.getAttribute("id").replace("forum-post-", "");
		WebElement replyInput = driver.findElement(By.id("forum-reply-input-" + postId));
		clearAndType(replyInput, answer);
		driver.findElement(By.id("forum-reply-btn-" + postId)).click();
		wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("forum-comments-" + postId), answer));
	}

	public void replyToQuestion(String title, String answer) {
		WebElement questionCard = getQuestionCardByTitle(title);
		String postId = questionCard.getAttribute("id").replace("forum-post-", "");
		openQuestionReplies(postId);
		WebElement replyInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("forum-reply-input-" + postId)));
		clearAndType(replyInput, answer);
		driver.findElement(By.id("forum-reply-btn-" + postId)).click();
		wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("forum-comments-" + postId), answer));
	}

	public void postBlankReplyToFirstQuestion() {
		openFirstQuestionReplies();
		WebElement firstPost = driver.findElements(By.cssSelector(".card.post[id^='forum-post-']")).get(0);
		String postId = firstPost.getAttribute("id").replace("forum-post-", "");
		WebElement replyInput = driver.findElement(By.id("forum-reply-input-" + postId));
		clearAndType(replyInput, "   ");
		driver.findElement(By.id("forum-reply-btn-" + postId)).click();
	}

	public List<String> getVisibleCategoryTags() {
		return driver.findElements(By.cssSelector(".card.post[id^='forum-post-'] .tag"))
				.stream().map(WebElement::getText).collect(Collectors.toList());
	}

	private void scrollToElement(WebElement element) {
		((JavascriptExecutor) driver).executeScript(
				"arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});",
				element
		);
	}

	private void openQuestionReplies(String postId) {
		if (driver.findElements(By.id("forum-comments-" + postId)).isEmpty()) {
			driver.findElement(By.id("forum-replies-toggle-" + postId)).click();
		}
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("forum-comments-" + postId)));
	}

	private WebElement getQuestionCardByTitle(String title) {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(questionCardXpath(title)));
	}

	private int extractReplyCount(String replyText) {
		Matcher matcher = Pattern.compile("\\d+").matcher(replyText);
		return matcher.find() ? Integer.parseInt(matcher.group()) : 0;
	}

	private By questionTitleXpath(String title) {
		return By.xpath("//h3[contains(@class,'q-title') and normalize-space()=" + xpathLiteral(title) + "]");
	}

	private By questionCardXpath(String title) {
		return By.xpath("//div[contains(@class,'card') and contains(@class,'post') and starts-with(@id,'forum-post-')]" +
				"[.//h3[contains(@class,'q-title') and normalize-space()=" + xpathLiteral(title) + "]]");
	}

	private String xpathLiteral(String value) {
		if (!value.contains("'")) {
			return "'" + value + "'";
		}
		if (!value.contains("\"")) {
			return "\"" + value + "\"";
		}
		StringBuilder concat = new StringBuilder("concat(");
		String[] parts = value.split("'");
		for (int i = 0; i < parts.length; i++) {
			if (i > 0) {
				concat.append(", \"'\", ");
			}
			concat.append("'").append(parts[i]).append("'");
		}
		return concat.append(")").toString();
	}

	private String getCategoryLabel(String categoryCode) {
		return switch (categoryCode) {
			case "CITIES" -> "Cities";
			case "TRANSPORT" -> "Transport";
			case "PG" -> "PG / Housing";
			default -> "General";
		};
	}
}

