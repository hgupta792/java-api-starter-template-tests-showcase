package api.clients;

import static io.restassured.RestAssured.given;

import io.restassured.response.Response;

import api.base.BaseApiClient;
import api.models.request.BookingRequest;

/** All booking calls. No assertions here: tests decide what is correct. */
public class BookingApiClient extends BaseApiClient {

    public Response ping() {
        return get("/ping");
    }

    public Response getBookingIds() {
        return get("/booking");
    }

    public Response getBookingIdsByName(String firstname, String lastname) {
        return get("/booking?firstname=" + firstname + "&lastname=" + lastname);
    }

    public Response getBooking(int id) {
        return get("/booking/" + id);
    }

    public Response createBooking(BookingRequest booking) {
        return post("/booking", booking);
    }

    public Response updateBooking(int id, BookingRequest booking) {
        return put("/booking/" + id, booking);
    }

    public Response partiallyUpdateBooking(int id, Object fields) {
        return patch("/booking/" + id, fields);
    }

    public Response updateBookingWithoutAuth(int id, BookingRequest booking) {
        return given().spec(anonymousSpec()).contentType("application/json").body(booking)
                .when().put("/booking/" + id);
    }

    public Response deleteBooking(int id) {
        return delete("/booking/" + id);
    }
}
