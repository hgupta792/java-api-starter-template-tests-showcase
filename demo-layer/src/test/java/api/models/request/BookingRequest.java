package api.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookingRequest {
    private String firstname;
    private String lastname;
    private Integer totalprice;
    private Boolean depositpaid;
    private BookingDates bookingdates;
    private String additionalneeds;

    @Getter
    public static class BookingDates {
        private String checkin;
        private String checkout;

        public BookingDates(String checkin, String checkout) {
            this.checkin = checkin;
            this.checkout = checkout;
        }
    }

    public static BookingRequestBuilder builder() {
        return new BookingRequestBuilder();
    }

    public static class BookingRequestBuilder {
        private final BookingRequest request = new BookingRequest();

        public BookingRequestBuilder withName(String firstname, String lastname) {
            request.firstname = firstname;
            request.lastname = lastname;
            return this;
        }

        public BookingRequestBuilder withTotalPrice(int totalprice) {
            request.totalprice = totalprice;
            return this;
        }

        public BookingRequestBuilder withDepositPaid(boolean depositpaid) {
            request.depositpaid = depositpaid;
            return this;
        }

        public BookingRequestBuilder withDates(String checkin, String checkout) {
            request.bookingdates = new BookingDates(checkin, checkout);
            return this;
        }

        public BookingRequestBuilder withAdditionalNeeds(String additionalneeds) {
            request.additionalneeds = additionalneeds;
            return this;
        }

        public BookingRequest build() {
            return request;
        }
    }
}
