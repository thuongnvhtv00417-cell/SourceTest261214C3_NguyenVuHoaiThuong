package com.demo.selenium.tests;

import com.demo.AppServer;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Lớp nền cho các test Selenium: khởi động Embedded Tomcat trong cùng JVM,
 * mở/đóng trình duyệt cho từng test và tự chụp màn hình khi test thất bại.
 */
public abstract class BaseSeleniumTest {

    protected static final int PORT = 8089;
    protected static final String BASE_URL = "http://localhost:" + PORT;
    private static final Path SCREENSHOT_DIR = Path.of("target", "screenshots");
    private static boolean serverStarted = false;

    protected WebDriver driver;
    private String failedTestName;

    // TestWatcher chỉ ghi nhận tên test fail; ảnh chụp được chụp trong @AfterEach,
    // trước khi driver.quit(). Chụp ở đây (sau AfterEach) sẽ lỗi "Session ID is null".
    @RegisterExtension
    TestWatcher screenshotOnFailure = new TestWatcher() {
        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            failedTestName = context.getDisplayName();
        }
    };

    @BeforeAll
    static synchronized void startServer() throws Exception {
        if (!serverStarted) {
            Tomcat tomcat = AppServer.createAndStart(PORT);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    tomcat.stop();
                    tomcat.destroy();
                } catch (Exception ignored) {
                    // bỏ qua khi JVM đang tắt
                }
            }));
            serverStarted = true;
        }
    }

    @BeforeEach
    void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless") || System.getenv("CI") != null) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1366,900");
        driver = new ChromeDriver(options);
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            if (failedTestName != null) {
                takeScreenshot("FAILED_" + failedTestName);
            }
            driver.quit();
        }
        failedTestName = null;
    }

    protected void takeScreenshot(String name) {
        if (driver == null) {
            return;
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String fileName = name.replaceAll("[^a-zA-Z0-9_-]", "_") + ".png";
            Files.copy(src.toPath(), SCREENSHOT_DIR.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            System.err.println("Không chụp được màn hình: " + e.getMessage());
        }
    }
}
