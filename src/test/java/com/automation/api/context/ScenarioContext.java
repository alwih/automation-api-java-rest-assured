package com.automation.api.context;

import io.restassured.response.Response;

/**
 * State shared between step classes of one scenario.
 * Cucumber PicoContainer creates a new instance for every scenario.
 */
public class ScenarioContext {

    private Response response;

    public Response getResponse() {
        return response;
    }

    public void setResponse(Response response) {
        this.response = response;
    }
}
