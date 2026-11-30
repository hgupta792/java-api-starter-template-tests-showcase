package api.clients;

import io.restassured.response.Response;

import api.base.AuthContext;
import api.base.BaseApiClient;
import api.models.request.BookerAuthRequest;

public class BookerAuthClient extends BaseApiClient {

    public Response createToken(String username, String password) {
        return post("/auth", new BookerAuthRequest(username, password));
    }

    /** Logs in and stores the token, so every later call sends it automatically. */
    public void loginAndStoreToken(String username, String password) {
        String token = createToken(username, password).jsonPath().getString("token");
        AuthContext.setToken(token);
    }
}
