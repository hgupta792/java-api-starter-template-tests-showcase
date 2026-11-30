package api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

/** Body of POST /booking: the new id plus an echo of the booking. */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateBookingResponse {
    private Integer bookingid;
    private BookingResponse booking;
}
