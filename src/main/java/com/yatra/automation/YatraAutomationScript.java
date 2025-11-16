package com.yatra.automation;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeoutException;

import javax.xml.xpath.XPath;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class YatraAutomationScript {
	public static void main(String[] args) throws InterruptedException, TimeoutException {

		ChromeOptions chromeOptions = new ChromeOptions();
		chromeOptions.addArguments("--disable notifications");// arguments to use before launching browser
		WebDriver wd = new ChromeDriver(); // Launch Browser

		WebDriverWait wait = new WebDriverWait(wd, Duration.ofSeconds(20));
		wd.get("https://www.yatra.com/");
		closePopUp(wait);
		wd.manage().window().maximize();

		

		clickOnDepartureDate(wait);

		WebElement currentMonthWebElement = selectMonthFromCalendar(wait, 0); // current Month
		WebElement nextMonthWebElement = selectMonthFromCalendar(wait, 1); // Next Month

		Thread.sleep(3000);

		String lowestPriceForCurrentMonth = getMeLowestPrice(currentMonthWebElement);
		String lowestPriceForNextMonth = getMeLowestPrice(nextMonthWebElement);

		System.out.println(lowestPriceForCurrentMonth);
		System.out.println(lowestPriceForNextMonth);

		compareTwoMonthsPrices(lowestPriceForCurrentMonth, lowestPriceForNextMonth);

	}

	private static void closePopUp(WebDriverWait wait) throws TimeoutException {

		By popUpLocator = By.xpath("//div[contains(@class, \"style_popup\")][1]");

		WebElement popUpElement = wait.until(ExpectedConditions.visibilityOfElementLocated(popUpLocator));
		WebElement crossButton = popUpElement.findElement(By.xpath(".//img[@alt=\"cross\"]"));
		crossButton.click();

	}

	private static String getMeLowestPrice(WebElement monthWebElement) {
		By priceLocator = By.xpath(".//span[contains(@class,custom-day-content )]");// to find within the element
		// mentioned
		List<WebElement> priceList = monthWebElement.findElements(priceLocator);

		int lowestPrice = Integer.MAX_VALUE;
		WebElement priceElement = null;
		for (WebElement price : priceList) {
			String priceString = price.getText();
			if (priceString.length() > 0) {
				priceString = priceString.replace("₹", "").replace(",", "");
				System.out.println(priceString);

				int priceInt = Integer.parseInt(priceString);
				if (priceInt < lowestPrice) {
					lowestPrice = priceInt;
					priceElement = price;
				}
			}
		}

		WebElement dateElement = priceElement.findElement(By.xpath(".//../.."));
		String result = dateElement.getAttribute("aria-label") + "--- Price is Rs" + lowestPrice;
		return result;

	}

	public static void compareTwoMonthsPrices(String currentMonthPrice, String nextMonthPrice) {

		int currentMonthRSIndex = currentMonthPrice.indexOf("Rs");
		int nextMonthRSIndex = nextMonthPrice.indexOf("Rs");

		String currentPrice = currentMonthPrice.substring(currentMonthRSIndex + 2);
		String nextPrice = nextMonthPrice.substring(nextMonthRSIndex + 2);

		int current = Integer.parseInt(currentPrice);
		int next = Integer.parseInt(nextPrice);

		if (current < next) {
			System.out.println("The lowest price for the two months is" + current);
		}

		else if (current == next) {
			System.out.println("Price is same for both months! Choose whatever you prefer!!");

		}

		else {
			System.out.println("The lowest price for the two months is" + next);

		}

	}

	public static WebElement selectMonthFromCalendar(WebDriverWait wait, int index) {
		By CalendarMonthsLocator = By.xpath("//div[@class=\"react-datepicker__month-container\"]");
		List<WebElement> CalendarMonthsList = wait
				.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(CalendarMonthsLocator));
		// CalendarMonthsWebElement.click();
		System.out.println(CalendarMonthsList.size());
		WebElement monthCalendarWebElement = CalendarMonthsList.get(index);
		return monthCalendarWebElement;
	}

	public static void clickOnDepartureDate(WebDriverWait wait) {
		By DepartureDateButtonLocator = By.xpath("//div[@aria-label=\'Departure Date inputbox\'] and @role='button')");
		// WebElement DepartureDateButton=wd.findElement(DepartureDateButtonLocator);
		// unsynchronised

		WebElement DepartureDateButton = wait
				.until(ExpectedConditions.elementToBeClickable(DepartureDateButtonLocator));
		DepartureDateButton.click();
	}

}
