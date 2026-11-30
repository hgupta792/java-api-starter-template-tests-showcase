package api.models.request;

import lombok.Getter;

@Getter
public class BookerAuthRequest {
    private final String username;
    private final String password;

    public BookerAuthRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }
}
