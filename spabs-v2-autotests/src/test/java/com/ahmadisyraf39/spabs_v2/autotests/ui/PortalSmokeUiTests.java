package com.ahmadisyraf39.spabs_v2.autotests.ui;

import com.ahmadisyraf39.spabs_v2.autotests.config.TestConfig;
import com.ahmadisyraf39.spabs_v2.autotests.support.TestDataApi;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PortalSmokeUiTests extends BaseUiTest {

    private static final String ADMIN_EMAIL = "admin.sample@spabs.example";
    private static final String COACH_EMAIL = "coach1@spabs.example";
    private static final String PARENT_EMAIL = "parent1@spabs.example";

    private static final By SIDEBAR = By.cssSelector("[data-testid='sidebar-nav']");
    private static final By SPINNER = By.cssSelector(".loading-spinner");
    private static final By ERROR_ALERT = By.cssSelector("[role='alert'].alert-error");

    private int teamId;
    private int childId;
    private int activityId;
    private int announcementId;
    private int parentUserId;
    private int skillId;

    @BeforeClass(alwaysRun = true)
    public void createTestData() {
        TestDataApi adminApi = TestDataApi.loginAs(ADMIN_EMAIL, SAMPLE_PASSWORD);
        long ts = System.currentTimeMillis();
        String today = LocalDate.now().toString();

        int coachId = TestDataApi.loginAs(COACH_EMAIL, SAMPLE_PASSWORD).getMyCoachId();
        int parentId = TestDataApi.loginAs(PARENT_EMAIL, SAMPLE_PASSWORD).getMyParentId();

        teamId = adminApi.createTeam("Smoke Team " + ts);
        adminApi.assignCoachToTeam(coachId, teamId);

        childId = adminApi.createPlayer("Smoke Child " + ts);
        adminApi.linkPlayerToParent(childId, parentId);
        adminApi.addPlayerToTeam(childId, teamId, today);

        int otherTeamId = adminApi.createTeam("Smoke Other Team " + ts);
        adminApi.addPlayerToTeam(childId, otherTeamId, today);

        String tomorrow = LocalDateTime.now().plusDays(1)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
        activityId = adminApi.createActivity(teamId, tomorrow);
        announcementId = adminApi.createAnnouncement(teamId, "Smoke Announcement " + ts);

        int feeItemId = adminApi.createFeeItem("Smoke Fee " + ts, "50.00");
        adminApi.assignFee(childId, feeItemId, teamId, LocalDate.now().plusDays(30).toString());

        parentUserId = adminApi.getUserIdByEmail(PARENT_EMAIL);
        skillId = adminApi.getIds("/skills").get(0);
    }

    @Test(groups = "smoke")
    public void admin_mainPagesLoad() {
        loginAs(ADMIN_EMAIL, SAMPLE_PASSWORD, "/dashboard/admin");
        assertPagesLoad(List.of(
                "/dashboard/admin",
                "/users",
                "/users/" + parentUserId,
                "/players",
                "/players/" + childId,
                "/players/" + childId + "/attendance",
                "/players/" + childId + "/progress",
                "/teams",
                "/teams/" + teamId,
                "/activities",
                "/activities/" + activityId,
                "/skills",
                "/skills/" + skillId,
                "/fee-items",
                "/fee-records",
                "/inventory",
                "/sponsors",
                "/sponsorships",
                "/announcements",
                "/announcements/" + announcementId,
                "/coach-payments",
                "/finance-transactions",
                "/profile"));
    }

    @Test(groups = "smoke")
    public void coach_mainPagesLoad() {
        loginAs(COACH_EMAIL, SAMPLE_PASSWORD, "/dashboard/coach");
        String playerPage = "/dashboard/coach/teams/" + teamId + "/players/" + childId;
        assertPagesLoad(List.of(
                "/dashboard/coach",
                "/dashboard/coach/activities",
                "/dashboard/coach/activities/" + activityId,
                "/dashboard/coach/teams",
                "/dashboard/coach/teams/" + teamId,
                playerPage,
                playerPage + "/progress",
                "/dashboard/coach/payroll",
                "/dashboard/coach/inventory",
                "/dashboard/coach/announcements",
                "/dashboard/coach/announcements/" + announcementId,
                "/profile"));
    }

    @Test(groups = "smoke")
    public void parent_mainPagesLoad() {
        loginAs(PARENT_EMAIL, SAMPLE_PASSWORD, "/dashboard/parent");
        String childPage = "/dashboard/parent/children/" + childId;
        assertPagesLoad(List.of(
                "/dashboard/parent",
                "/dashboard/parent/players",
                childPage,
                childPage + "/fees",
                childPage + "/attendance",
                childPage + "/progress",
                "/dashboard/parent/fees",
                "/dashboard/parent/activities",
                "/dashboard/parent/activities/" + activityId,
                "/dashboard/parent/announcements",
                "/dashboard/parent/announcements/" + announcementId,
                "/profile"));
    }

    private void assertPagesLoad(List<String> paths) {
        SoftAssert softAssert = new SoftAssert();
        for (String path : paths) {
            softAssert.assertNull(problemOn(path), "Page " + path);
        }
        softAssert.assertAll();
    }

    // Returns a description of what's wrong with the page, or null if it loaded fine
    private String problemOn(String path) {
        driver.get(TestConfig.BASE_URL + path);
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(SIDEBAR));
        } catch (TimeoutException e) {
            return "the app didn't render (blank page or crash; check the browser console) at "
                    + driver.getCurrentUrl();
        }
        try {
            wait.until(d -> d.findElements(SPINNER).isEmpty());
        } catch (TimeoutException e) {
            return "still loading after 10 s";
        }
        if (!driver.getCurrentUrl().endsWith(path)) {
            return "redirected to " + driver.getCurrentUrl();
        }
        List<WebElement> errors = driver.findElements(ERROR_ALERT);
        if (!errors.isEmpty()) {
            return "shows an error: " + errors.get(0).getText();
        }
        if (driver.findElements(SIDEBAR).isEmpty()) {
            return "the page went blank after loading (crash; check the browser console)";
        }
        return null;
    }
}