package com.bank.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Automated Selenium UI Tests (login.html, dashboard.html, admin.html)")
class DashboardUITest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        try {
            ChromeOptions chromeOptions = new ChromeOptions();
            chromeOptions.addArguments("--headless=new", "--window-size=1280,900", "--disable-gpu");
            driver = new ChromeDriver(chromeOptions);
        } catch (Exception chromeUnavailable) {
            EdgeOptions edgeOptions = new EdgeOptions();
            edgeOptions.addArguments("--headless=new", "--window-size=1280,900", "--disable-gpu");
            driver = new EdgeDriver(edgeOptions);
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private String guiUrl(String fileWithQuery) {
        String[] parts = fileWithQuery.split("\\?", 2);
        String base = Path.of("src/main/resources/gui/" + parts[0]).toAbsolutePath().toUri().toString();
        return parts.length > 1 ? base + "?" + parts[1] : base;
    }

    private void captureScreenshot(String fileName) {
        try {
            Path dir = Path.of("docs/ui_screenshots");
            Files.createDirectories(dir);
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(src.toPath(), dir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
            // Screenshot capture is supplementary evidence and should not fail assertions
        }
    }

    // =========================================================================
    // PAGE 1: LOGIN & ROLE SELECTION TESTS (UI01 - UI03)
    // =========================================================================

    @Test
    @DisplayName("UI01: Login page validates blank and malformed Client ID (ACC-XXXX)")
    void ui01_loginClientIdValidation() {
        driver.get(guiUrl("login.html"));

        WebElement clientIdInput = driver.findElement(By.id("client-id"));
        WebElement passwordInput = driver.findElement(By.id("password"));
        WebElement loginBtn = driver.findElement(By.id("login-btn"));
        WebElement errorBox = driver.findElement(By.id("login-error"));

        // 1. Blank Client ID
        passwordInput.sendKeys("pass12");
        driver.findElement(By.id("role-client")).click();
        loginBtn.click();
        assertTrue(errorBox.isDisplayed());
        assertEquals("Client ID cannot be blank.", errorBox.getText());

        // 2. Invalid Client ID format (not ACC-XXXX)
        clientIdInput.sendKeys("12345");
        loginBtn.click();
        assertEquals("Invalid format. Expected format: ACC-XXXX.", errorBox.getText());
        assertTrue(driver.getCurrentUrl().contains("login.html"));

        captureScreenshot("ui_login_validation.png");
    }

    @Test
    @DisplayName("UI02: Login page validates Password/PIN length (4-8) and alphanumeric characters")
    void ui02_loginPasswordValidation() {
        driver.get(guiUrl("login.html"));

        WebElement clientIdInput = driver.findElement(By.id("client-id"));
        WebElement passwordInput = driver.findElement(By.id("password"));
        WebElement loginBtn = driver.findElement(By.id("login-btn"));
        WebElement errorBox = driver.findElement(By.id("login-error"));

        clientIdInput.sendKeys("ACC-1001");
        driver.findElement(By.id("role-client")).click();

        // 1. Too short (< 4 characters)
        passwordInput.sendKeys("123");
        loginBtn.click();
        assertEquals("Password must be at least 4 characters long.", errorBox.getText());

        // 2. Too long (> 8 characters)
        passwordInput.clear();
        passwordInput.sendKeys("123456789");
        loginBtn.click();
        assertEquals("Password cannot exceed 8 characters.", errorBox.getText());

        // 3. Special characters rejected
        passwordInput.clear();
        passwordInput.sendKeys("ab@12");
        loginBtn.click();
        assertEquals("Password must contain alphanumeric characters only.", errorBox.getText());
    }

    @Test
    @DisplayName("UI03: Login page enforces role selection and routes Client -> dashboard.html, Admin -> admin.html")
    void ui03_loginRoleValidationAndRouting() {
        driver.get(guiUrl("login.html"));

        WebElement clientIdInput = driver.findElement(By.id("client-id"));
        WebElement passwordInput = driver.findElement(By.id("password"));
        WebElement loginBtn = driver.findElement(By.id("login-btn"));
        WebElement errorBox = driver.findElement(By.id("login-error"));

        // 1. Missing role selection
        clientIdInput.sendKeys("ACC-1001");
        passwordInput.sendKeys("pass1234");
        loginBtn.click();
        assertEquals("Please select a user role.", errorBox.getText());

        // 2. Client role routes to dashboard.html
        driver.findElement(By.id("role-client")).click();
        loginBtn.click();
        wait.until(ExpectedConditions.urlContains("dashboard.html"));
        assertTrue(driver.getCurrentUrl().contains("dashboard.html"));

        // 3. Administrator role routes to admin.html
        driver.get(guiUrl("login.html"));
        driver.findElement(By.id("client-id")).sendKeys("ACC-9001");
        driver.findElement(By.id("password")).sendKeys("admin99");
        driver.findElement(By.id("role-admin")).click();
        driver.findElement(By.id("login-btn")).click();
        wait.until(ExpectedConditions.urlContains("admin.html"));
        assertTrue(driver.getCurrentUrl().contains("admin.html"));
    }

    // =========================================================================
    // PAGE 2: CLIENT ACCOUNT DASHBOARD TESTS (UI04 - UI10)
    // =========================================================================

    @Test
    @DisplayName("UI04: Dashboard renders client summary fields and dynamic Green/Orange/Red status badges")
    void ui04_dashboardSummaryAndStatusColors() {
        // Verified -> Green (.status-verified)
        driver.get(guiUrl("dashboard.html?account=ACC-1001&name=John%20Doe&balance=1000&status=Verified"));
        assertEquals("John Doe", driver.findElement(By.id("client-name")).getAttribute("value"));
        assertEquals("ACC-1001", driver.findElement(By.id("account-number")).getAttribute("value"));
        assertEquals("$1,000.00", driver.findElement(By.id("account-balance")).getAttribute("value"));
        WebElement statusVerified = driver.findElement(By.id("account-status"));
        assertEquals("Verified", statusVerified.getText());
        assertTrue(statusVerified.getAttribute("class").contains("status-verified"));

        // Suspended -> Orange (.status-suspended)
        driver.get(guiUrl("dashboard.html?account=ACC-2001&balance=1000&status=Suspended"));
        WebElement statusSuspended = driver.findElement(By.id("account-status"));
        assertEquals("Suspended", statusSuspended.getText());
        assertTrue(statusSuspended.getAttribute("class").contains("status-suspended"));

        // Closed -> Red (.status-closed)
        driver.get(guiUrl("dashboard.html?account=ACC-3001&balance=1000&status=Closed"));
        WebElement statusClosed = driver.findElement(By.id("account-status"));
        assertEquals("Closed", statusClosed.getText());
        assertTrue(statusClosed.getAttribute("class").contains("status-closed"));
    }

    @Test
    @DisplayName("UI05: Verified state enables all buttons and valid deposit updates balance & notification")
    void ui05_verifiedStateButtonsAndDepositFlow() {
        driver.get(guiUrl("dashboard.html?account=ACC-1001&balance=1000&status=Verified"));

        WebElement depositBtn = driver.findElement(By.id("deposit-btn"));
        WebElement withdrawBtn = driver.findElement(By.id("withdraw-btn"));
        WebElement transferBtn = driver.findElement(By.id("transfer-btn"));
        WebElement statementBtn = driver.findElement(By.id("statement-btn"));

        assertTrue(depositBtn.isEnabled());
        assertTrue(withdrawBtn.isEnabled());
        assertTrue(transferBtn.isEnabled());
        assertTrue(statementBtn.isEnabled());

        driver.findElement(By.id("amount-input")).sendKeys("200");
        depositBtn.click();

        assertEquals("$1,200.00", driver.findElement(By.id("account-balance")).getAttribute("value"));
        assertEquals("Deposit successful", driver.findElement(By.id("notification-box")).getText());
    }

    @Test
    @DisplayName("UI06: Verified state processes valid withdrawal and valid transfer")
    void ui06_verifiedWithdrawAndTransferFlow() {
        driver.get(guiUrl("dashboard.html?account=ACC-1001&balance=1000&status=Verified"));

        WebElement amountInput = driver.findElement(By.id("amount-input"));
        WebElement recipientInput = driver.findElement(By.id("recipient-input"));
        WebElement notificationBox = driver.findElement(By.id("notification-box"));
        WebElement balanceField = driver.findElement(By.id("account-balance"));

        // Valid withdrawal
        amountInput.sendKeys("150");
        driver.findElement(By.id("withdraw-btn")).click();
        assertEquals("$850.00", balanceField.getAttribute("value"));
        assertEquals("Withdrawal successful", notificationBox.getText());

        // Valid transfer
        amountInput.clear();
        amountInput.sendKeys("100");
        recipientInput.sendKeys("ACC-1002");
        driver.findElement(By.id("transfer-btn")).click();
        assertEquals("$750.00", balanceField.getAttribute("value"));
        assertEquals("Transfer successful", notificationBox.getText());
    }

    @Test
    @DisplayName("UI07: Suspended state disables Deposit, Withdraw, and Transfer while keeping View Statement enabled")
    void ui07_suspendedStateDisablesWithdrawAndTransfer() {
        driver.get(guiUrl("dashboard.html?account=ACC-2001&balance=1000&status=Suspended"));

        assertEquals("Suspended", driver.findElement(By.id("account-status")).getText());
        assertFalse(driver.findElement(By.id("deposit-btn")).isEnabled());
        assertFalse(driver.findElement(By.id("withdraw-btn")).isEnabled());
        assertFalse(driver.findElement(By.id("transfer-btn")).isEnabled());
        assertTrue(driver.findElement(By.id("statement-btn")).isEnabled());

        captureScreenshot("ui_dashboard_suspended.png");
    }

    @Test
    @DisplayName("UI08: Closed state disables Deposit, Withdraw, and Transfer while View Statement remains enabled")
    void ui08_closedStateDisablesAllTransactionButtons() {
        driver.get(guiUrl("dashboard.html?account=ACC-3001&balance=1000&status=Closed"));

        assertEquals("Closed", driver.findElement(By.id("account-status")).getText());
        assertFalse(driver.findElement(By.id("deposit-btn")).isEnabled());
        assertFalse(driver.findElement(By.id("withdraw-btn")).isEnabled());
        assertFalse(driver.findElement(By.id("transfer-btn")).isEnabled());
        assertTrue(driver.findElement(By.id("statement-btn")).isEnabled());

        captureScreenshot("ui_dashboard_closed.png");
    }

    @Test
    @DisplayName("UI09: Invalid amount inputs ('', 'abc', '0', '-50') show inline errors and leave balance unchanged")
    void ui09_invalidInputValidationErrors() {
        driver.get(guiUrl("dashboard.html?account=ACC-1001&balance=1000&status=Verified"));

        WebElement amountInput = driver.findElement(By.id("amount-input"));
        WebElement depositBtn = driver.findElement(By.id("deposit-btn"));
        WebElement notificationBox = driver.findElement(By.id("notification-box"));
        WebElement balanceField = driver.findElement(By.id("account-balance"));

        // Blank input
        depositBtn.click();
        assertEquals("Error: Amount is required", notificationBox.getText());
        assertEquals("$1,000.00", balanceField.getAttribute("value"));

        // Non-numeric input
        amountInput.sendKeys("abc");
        depositBtn.click();
        assertEquals("Error: Invalid numeric amount", notificationBox.getText());
        assertEquals("$1,000.00", balanceField.getAttribute("value"));

        // Zero input
        amountInput.clear();
        amountInput.sendKeys("0");
        depositBtn.click();
        assertEquals("Error: Amount must be greater than zero", notificationBox.getText());
        assertEquals("$1,000.00", balanceField.getAttribute("value"));

        // Negative input
        amountInput.clear();
        amountInput.sendKeys("-50");
        depositBtn.click();
        assertEquals("Error: Amount must be greater than zero", notificationBox.getText());
        assertEquals("$1,000.00", balanceField.getAttribute("value"));
    }

    @Test
    @DisplayName("UI10: Overdraft, $1000 transfer limit, notification reset, and View Statement across all states")
    void ui10_overdraftTransferLimitNotificationResetAndStatements() {
        driver.get(guiUrl("dashboard.html?account=ACC-1001&balance=1500&status=Verified"));

        WebElement amountInput = driver.findElement(By.id("amount-input"));
        WebElement recipientInput = driver.findElement(By.id("recipient-input"));
        WebElement notificationBox = driver.findElement(By.id("notification-box"));
        WebElement balanceField = driver.findElement(By.id("account-balance"));

        // 1. Valid deposit sets "Deposit successful"
        amountInput.sendKeys("100");
        driver.findElement(By.id("deposit-btn")).click();
        assertEquals("Deposit successful", notificationBox.getText());
        assertEquals("$1,600.00", balanceField.getAttribute("value"));

        // 2. Overdraft withdrawal MUST clear stale "Deposit successful" text
        amountInput.clear();
        amountInput.sendKeys("99999");
        driver.findElement(By.id("withdraw-btn")).click();
        assertNotEquals("Deposit successful", notificationBox.getText());
        assertTrue(notificationBox.getText().contains("Withdrawal failed"));
        assertEquals("$1,600.00", balanceField.getAttribute("value"));

        // 3. Transfer exceeding $1,000.00 daily limit is rejected even with $1,600 balance
        amountInput.clear();
        amountInput.sendKeys("1000.01");
        recipientInput.sendKeys("ACC-1002");
        driver.findElement(By.id("transfer-btn")).click();
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1000.0)", notificationBox.getText());
        assertEquals("$1,600.00", balanceField.getAttribute("value"));

        // 4. View Statement works in Verified, Suspended, and Closed states
        for (String state : new String[]{"Verified", "Suspended", "Closed"}) {
            driver.get(guiUrl("dashboard.html?account=ACC-1001&balance=1000&status=" + state));
            driver.findElement(By.id("statement-btn")).click();
            assertTrue(driver.findElement(By.id("statement-panel")).isDisplayed());
        }
    }

    // =========================================================================
    // PAGE 3: ADMIN WORKFLOW & LIVE LOCKOUT TESTS (UI11 - UI12)
    // =========================================================================

    @Test
    @DisplayName("UI11: Admin page executes valid transitions, updates Audit Log, and blocks illegal transitions")
    void ui11_adminStateTransitionsAndIllegalTransitionBlocking() {
        driver.get(guiUrl("admin.html"));
        driver.findElement(By.id("reset-data-btn")).click();

        // 1. Valid transition: Unverified ACC-1002 -> Verify -> Verified
        driver.findElement(By.id("verify-ACC-1002")).click();
        assertEquals("Verified", driver.findElement(By.id("status-ACC-1002")).getText());
        assertTrue(driver.findElement(By.id("status-ACC-1002")).getAttribute("class").contains("status-verified"));

        // 2. Valid transition: Suspended ACC-2001 -> Appeal -> Verified
        driver.findElement(By.id("appeal-ACC-2001")).click();
        assertEquals("Verified", driver.findElement(By.id("status-ACC-2001")).getText());

        // 3. Illegal transition: Closed ACC-3001 -> Appeal MUST be blocked!
        driver.findElement(By.id("appeal-ACC-3001")).click();
        assertEquals("Closed", driver.findElement(By.id("status-ACC-3001")).getText());
        String adminAlert = driver.findElement(By.id("admin-notification")).getText();
        assertTrue(adminAlert.contains("Illegal transition blocked"));
        assertTrue(driver.findElement(By.id("audit-log")).getText().contains("BLOCKED"));

        captureScreenshot("ui_admin_illegal_transition_blocked.png");
    }

    @Test
    @DisplayName("UI12: Admin clicking Suspend on ACC-1001 immediately locks out client dashboard features")
    void ui12_adminSuspendImmediatelyLocksClientDashboard() {
        driver.get(guiUrl("admin.html"));
        driver.findElement(By.id("reset-data-btn")).click();

        // Admin suspends ACC-1001
        assertEquals("Verified", driver.findElement(By.id("status-ACC-1001")).getText());
        driver.findElement(By.id("suspend-ACC-1001")).click();
        assertEquals("Suspended", driver.findElement(By.id("status-ACC-1001")).getText());
        assertTrue(driver.findElement(By.id("status-ACC-1001")).getAttribute("class").contains("status-suspended"));

        // Navigate directly to ACC-1001's Client Dashboard via the (View) link
        driver.findElement(By.id("open-dashboard-ACC-1001")).click();
        wait.until(ExpectedConditions.urlContains("dashboard.html"));

        // Dashboard reflects Suspended state and locks Deposit, Withdraw & Transfer automatically
        assertEquals("Suspended", driver.findElement(By.id("account-status")).getText());
        assertFalse(driver.findElement(By.id("deposit-btn")).isEnabled());
        assertFalse(driver.findElement(By.id("withdraw-btn")).isEnabled());
        assertFalse(driver.findElement(By.id("transfer-btn")).isEnabled());
        assertTrue(driver.findElement(By.id("statement-btn")).isEnabled());
    }
}
