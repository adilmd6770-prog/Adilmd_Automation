package demo.wrappers;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class Wrappers {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final int DEFAULT_TIMEOUT = 15;

    public Wrappers(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
    }

    // ─────────────────────────────────────────────────────────────────
    // Navigation
    // ─────────────────────────────────────────────────────────────────

    /** Navigate to a URL and wait for page to load. */
    public void goToURL(String url) {
        System.out.println("[NAV] Navigating to: " + url);
        driver.get(url);
        waitForPageLoad();
    }

    /** Return the current browser URL. */
    public String getCurrentURL() {
        return driver.getCurrentUrl();
    }

    // ─────────────────────────────────────────────────────────────────
    // Element Interactions
    // ─────────────────────────────────────────────────────────────────

    /** Click an element after waiting for it to be clickable. */
    public void click(By locator) {
        System.out.println("[CLICK] " + locator);
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        scrollIntoView(el);
        el.click();
    }

    /** Click a WebElement directly. */
    public void click(WebElement element) {
        System.out.println("[CLICK] WebElement");
        scrollIntoView(element);
        element.click();
    }

    /** Type text into an input field using robust clearance combos. */
    public void type(By locator, String text) {
        System.out.println("[TYPE] '" + text + "' into " + locator);
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        scrollIntoView(el);
        
        // Robust clear combo for framework-heavy inputs
        el.sendKeys(Keys.CONTROL + "a");
        el.sendKeys(Keys.BACK_SPACE);
        el.clear(); 
        
        el.sendKeys(text);
    }

    /** Press ENTER on an element. */
    public void pressEnter(By locator) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.sendKeys(Keys.RETURN);
    }

    /** Get trimmed visible text of an element. */
    public String getText(By locator) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        return el.getText().trim();
    }

    /** Get trimmed visible text of a WebElement. */
    public String getText(WebElement element) {
        return element.getText().trim();
    }

    // ─────────────────────────────────────────────────────────────────
    // Wait Utilities
    // ─────────────────────────────────────────────────────────────────

    /** Wait for an element to be visible and return it. */
    public WebElement waitForVisibility(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Wait for all elements matching locator to be visible. */
    public List<WebElement> waitForAllVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    /** Wait for the page's document.readyState to be "complete". */
    public void waitForPageLoad() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(30)).until(
                d -> ((JavascriptExecutor) d)
                        .executeScript("return document.readyState").equals("complete")
            );
        } catch (TimeoutException e) {
            System.out.println("[WARN] Page load timed out – continuing anyway.");
        }
    }

    /** Hard sleep (use sparingly). */
    public void sleep(long millis) {
        try { Thread.sleep(millis); } catch (InterruptedException ignored) {}
    }

    // ─────────────────────────────────────────────────────────────────
    // Scroll Utilities
    // ─────────────────────────────────────────────────────────────────

    /** Scroll the element into the viewport. */
    public void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        sleep(400);
    }

    /** Scroll to the very bottom of the page. */
    public void scrollToBottom() {
        ((JavascriptExecutor) driver)
                .executeScript("window.scrollTo(0, document.body.scrollHeight);");
        sleep(1000);
    }

    /** Scroll to the very top of the page. */
    public void scrollToTop() {
        ((JavascriptExecutor) driver)
                .executeScript("window.scrollTo(0, 0);");
        sleep(500);
    }

    /** Scroll a horizontally scrollable container shelf to the extreme right by clicking its right arrow button. */
    public void scrollToRight(WebElement element) {
        System.out.println("[SCROLL] Advancing shelf to the extreme right edge...");
        try {
            // Locate the explicit right arrow icon/button within the horizontal container block structure
            List<WebElement> rightButtons = element.findElements(By.xpath(
                ".//button[@aria-label='Next' or @id='button']" +
                " | ancestor::ytd-shelf-renderer//div[@id='right-arrow']//button" +
                " | .//div[@id='right-arrow']//button"
            ));
            
            if (!rightButtons.isEmpty()) {
                WebElement rightArrow = rightButtons.get(0);
                int limit = 0;
                // Repeatedly click the next arrow button until it becomes disabled or invisible
                while (rightArrow.isDisplayed() && rightArrow.isEnabled() && limit < 8) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", rightArrow);
                    sleep(600);
                    limit++;
                }
            } else {
                // Fallback to raw JS scroll manipulation if button elements are missing
                ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollLeft = arguments[0].scrollWidth;", element);
                sleep(800);
            }
        } catch (Exception e) {
            // Final safety wrapper fallback
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollLeft = arguments[0].scrollWidth;", element);
            sleep(800);
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // YouTube-Specific Helpers
    // ─────────────────────────────────────────────────────────────────

    /** Dismiss the YouTube sign-in / cookie consent popup if it appears. */
    public void dismissYouTubePopups() {
        String[] dismissXpaths = {
            "//button[contains(., 'Reject all')]",
            "//button[contains(., 'No thanks')]",
            "//button[@aria-label='Dismiss']",
            "//tp-yt-paper-dialog//button[contains(@class,'close')]"
        };
        for (String xpath : dismissXpaths) {
            try {
                List<WebElement> buttons = driver.findElements(By.xpath(xpath));
                if (!buttons.isEmpty() && buttons.get(0).isDisplayed()) {
                    buttons.get(0).click();
                    sleep(600);
                    System.out.println("[POPUP] Dismissed popup via: " + xpath);
                }
            } catch (Exception ignored) {}
        }
    }

    /** Click a YouTube sidebar / guide link by its label text. */
    public void clickSidebarLink(String linkText) {
        By locator = By.xpath(
            "//ytd-guide-entry-renderer//yt-formatted-string[normalize-space(text())='" + linkText + "']" +
            " | //ytd-guide-section-renderer//yt-formatted-string[normalize-space(text())='" + linkText + "']"
        );
        System.out.println("[SIDEBAR] Clicking: " + linkText);
        click(locator);
        sleep(1500);
    }

    /** Search YouTube for the given query using the search bar. */
    public void searchYouTube(String query) {
        By searchBox = By.name("search_query");
        By searchBtn = By.id("search-icon-legacy");

        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(searchBox));
        } catch (TimeoutException e) {
            try {
                click(By.xpath("//button[@aria-label='Search']"));
            } catch (Exception ignored) {}
        }

        type(searchBox, query);
        sleep(400);

        try {
            click(searchBtn);
        } catch (Exception e) {
            pressEnter(searchBox);
        }
        waitForPageLoad();
        sleep(1500);
    }

    /** Click on a YouTube tab (Films, Music, News). */
    public void clickYouTubeTab(String tabText) {
        By tabLocator = By.xpath(
            "//yt-tab-shape[normalize-space(@tab-title)='" + tabText + "']" +
            " | //paper-tab[normalize-space(.)='" + tabText + "']" +
            " | //a[contains(@class,'tab') and normalize-space(.)='" + tabText + "']"
        );
        System.out.println("[TAB] Clicking tab: " + tabText);
        click(tabLocator);
        sleep(1500);
    }

    // ─────────────────────────────────────────────────────────────────
    // Utility Helpers
    // ─────────────────────────────────────────────────────────────────

    /** Extract integer from text (e.g., "1,234 views" → 1234). */
    public int extractNumber(String text) {
        if (text == null || text.isEmpty()) return 0;
        String digits = text.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? 0 : Integer.parseInt(digits);
    }

    /** Parse YouTube views text into a long. Handles K, M, B, Cr suffixes. */
    public long parseViews(String viewsText) {
        if (viewsText == null || viewsText.isEmpty()) return 0;

        viewsText = viewsText.toLowerCase().replace("views", "").trim();

        double multiplier = 1;
        if (viewsText.contains("k")) {
            multiplier = 1_000;
            viewsText = viewsText.replace("k", "");
        } else if (viewsText.contains("m")) {
            multiplier = 1_000_000;
            viewsText = viewsText.replace("m", "");
        } else if (viewsText.contains("b")) {
            multiplier = 1_000_000_000;
            viewsText = viewsText.replace("b", "");
        } else if (viewsText.contains("cr")) { 
            multiplier = 10_000_000; 
            viewsText = viewsText.replace("cr", "");
        }

        viewsText = viewsText.replaceAll("[^0-9.]", "");

        if (viewsText.isEmpty()) return 0;

        double base = Double.parseDouble(viewsText);
        return (long) (base * multiplier);
    }

    /** Try to find element, return null if not found. */
    public WebElement tryFind(By locator) {
        List<WebElement> els = driver.findElements(locator);
        return els.isEmpty() ? null : els.get(0);
    }

    // ─────────────────────────────────────────────────────────────────
    // Print Helpers
    // ─────────────────────────────────────────────────────────────────

    /** Print a section header to console for easy log reading. */
    public void logSection(String title) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("  " + title);
        System.out.println("=".repeat(60));
    }
}