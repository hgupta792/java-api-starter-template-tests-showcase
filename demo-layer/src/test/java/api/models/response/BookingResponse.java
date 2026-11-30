package api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

/** Body of GET /booking/{id} and of PUT/PATCH responses. */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingResponse {
    private String firstname;
    private String lastname;
    private Integer totalprice;
    private Boolean depositpaid;
    private Dates bookingdates;
    private String additionalneeds;

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Dates {
        private String checkin;
        private String checkout;
    }
}
