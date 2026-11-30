package api.tests;

import static org.hamcrest.Matchers.hasItem;

import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import api.base.AuthContext;
import api.base.BaseTest;
import api.base.ConfigLoader;
import api.base.TestConfig;
import api.clients.BookerAuthClient;
import api.clients.BookingApiClient;
import api.data.BookingDataBuilder;
import api.listeners.ExtentTestListener;
import api.models.request.BookingRequest;
import api.models.response.BookingResponse;
import api.models.response.CreateBookingResponse;
import api.utils.ExtentManager;
import api.utils.ResponseAssertions;
import io.restassured.response.Response;

/**
 * Booking API checks for Restful Booker (public practice API).
 * Built on the ReleaseOak Java API Automation Starter: only the client, models,
 * data builder, this class and the JSON test data were added.
 */
@ExtendWith(ExtentTestListener.class)
public class BookingAPITests extends BaseTest {

    private final BookingApiClient bookings = new BookingApiClient();
    private static Map<String, String> data;

    @BeforeAll
    static void login() {
        data = TestConfig.getTestSpecificData("booking");
        Map<String, String> admin = TestConfig.getTestSpecificData("adminLogin");
        // Starter v1.1 convention: credentials come from -Dauth.username / env AUTH_USERNAME etc.
        // The JSON values are Restful Booker's published demo login, used only as a fallback.
        new BookerAuthClient().loginAndStoreToken(
                ConfigLoader.get("auth.username", admin.get("username")),
                ConfigLoader.get("auth.password", admin.get("password")));
    }

    private CreateBookingResponse createOne(BookingRequest booking) {
        Response response = bookings.createBooking(booking);
        ResponseAssertions.assertStatusCode(response, 200);
        return response.as(CreateBookingResponse.class);
    }

    @Test
    void healthCheckResponds() {
        ExtentManager.createTest("Health check responds");
        ResponseAssertions.assertStatusCode(bookings.ping(), 201);
    }

    @Test
    void createdBookingCanBeReadBack() {
        ExtentManager.createTest("A created booking can be read back unchanged");
        BookingRequest booking = BookingDataBuilder.validBooking(data);

        CreateBookingResponse created = createOne(booking);
        ExtentManager.log("Created booking id " + created.getBookingid());

        BookingResponse read = bookings.getBooking(created.getBookingid()).as(BookingResponse.class);
        ResponseAssertions.assertEqualValues(booking.getLastname(), read.getLastname());
        ResponseAssertions.assertEqualValues(String.valueOf(booking.getTotalprice()), String.valueOf(read.getTotalprice()));
        ResponseAssertions.assertEqualValues(booking.getBookingdates().getCheckin(), read.getBookingdates().getCheckin());
    }

    @Test
    void newBookingAppearsInSearchByName() {
        ExtentManager.createTest("A new booking can be found by guest name");
        BookingRequest booking = BookingDataBuilder.validBooking(data);
        int id = createOne(booking).getBookingid();

        Response search = bookings.getBookingIdsByName(booking.getFirstname(), booking.getLastname());
        ResponseAssertions.assertStatusCode(search, 200);
        search.then().body("bookingid", hasItem(id));
    }

    @Test
    void updateWithTokenChangesBooking() {
        ExtentManager.createTest("An update with a valid token changes the booking");
        BookingRequest booking = BookingDataBuilder.validBooking(data);
        int id = createOne(booking).getBookingid();

        BookingRequest updated = BookingDataBuilder.updatedCopy(booking, 245, "Late checkout");
        Response response = bookings.updateBooking(id, updated);

        ResponseAssertions.assertStatusCode(response, 200);
        ResponseAssertions.assertFieldEquals(response, "totalprice", 245);
        ResponseAssertions.assertFieldEquals(response, "additionalneeds", "Late checkout");
    }

    @Test
    void partialUpdateChangesOnlyGivenField() {
        ExtentManager.createTest("A partial update changes only the given field");
        BookingRequest booking = BookingDataBuilder.validBooking(data);
        int id = createOne(booking).getBookingid();

        Response response = bookings.partiallyUpdateBooking(id, Map.of("additionalneeds", "Airport pickup"));

        ResponseAssertions.assertStatusCode(response, 200);
        ResponseAssertions.assertFieldEquals(response, "additionalneeds", "Airport pickup");
        ResponseAssertions.assertFieldEquals(response, "lastname", booking.getLastname());
    }

    @Test
    void updateWithoutTokenIsRefused() {
        ExtentManager.createTest("An update without a token is refused");
        BookingRequest booking = BookingDataBuilder.validBooking(data);
        int id = createOne(booking).getBookingid();

        Response response = bookings.updateBookingWithoutAuth(id, BookingDataBuilder.updatedCopy(booking, 1, "x"));
        ResponseAssertions.assertStatusCode(response, 403);
    }

    @Test
    void deletedBookingIsGone() {
        ExtentManager.createTest("A deleted booking is gone");
        int id = createOne(BookingDataBuilder.validBooking(data)).getBookingid();

        Response del = bookings.deleteBooking(id);
        ExtentManager.log("DELETE returned " + del.getStatusCode()
                + " (finding: the API returns 201 Created for a delete; 200 or 204 would be expected)");
        ResponseAssertions.assertStatusCode(del, 201);
        ResponseAssertions.assertStatusCode(bookings.getBooking(id), 404);
    }

    @Test
    void wrongPasswordGetsNoToken() {
        ExtentManager.createTest("A wrong password gets no token");
        Response response = new BookerAuthClient().createToken("admin", "wrong-password");
        ExtentManager.log("Auth returned HTTP " + response.getStatusCode()
                + " (finding: a failed login returns 200 with a 'reason' field; 401 would be expected)");
        ResponseAssertions.assertFieldEquals(response, "reason", "Bad credentials");
        if (response.jsonPath().getString("token") != null) {
            throw new AssertionError("A token was issued for a wrong password");
        }
    }

    @Test
    void incompleteBookingIsRejected() {
        ExtentManager.createTest("A booking missing required fields is rejected");
        Response response = bookings.createBooking(BookingDataBuilder.incompleteBooking());
        int status = response.getStatusCode();
        ExtentManager.log("Create with missing fields returned HTTP " + status
                + (status >= 500 ? " (finding: server error instead of a 400 validation message)" : ""));
        if (status < 400) {
            throw new AssertionError("Incomplete booking was accepted with HTTP " + status);
        }
    }
}
