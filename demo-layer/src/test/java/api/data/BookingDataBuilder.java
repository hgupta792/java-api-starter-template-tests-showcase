package api.data;

import java.util.Map;

import api.models.request.BookingRequest;

public class BookingDataBuilder {

    /** A valid booking from the JSON test data; a unique last name keeps tests independent. */
    public static BookingRequest validBooking(Map<String, String> data) {
        return BookingRequest.builder()
                .withName(data.get("firstname"), data.get("lastname") + "-" + System.nanoTime())
                .withTotalPrice(Integer.parseInt(data.get("totalprice")))
                .withDepositPaid(Boolean.parseBoolean(data.get("depositpaid")))
                .withDates(data.get("checkin"), data.get("checkout"))
                .withAdditionalNeeds(data.get("additionalneeds"))
                .build();
    }

    /** Same booking with a new price and needs, for update tests. */
    public static BookingRequest updatedCopy(BookingRequest original, int newPrice, String newNeeds) {
        return BookingRequest.builder()
                .withName(original.getFirstname(), original.getLastname())
                .withTotalPrice(newPrice)
                .withDepositPaid(original.getDepositpaid())
                .withDates(original.getBookingdates().getCheckin(), original.getBookingdates().getCheckout())
                .withAdditionalNeeds(newNeeds)
                .build();
    }

    /** Missing required fields: used to check how the API handles bad input. */
    public static BookingRequest incompleteBooking() {
        return BookingRequest.builder().withName("OnlyFirstName", null).build();
    }
}
