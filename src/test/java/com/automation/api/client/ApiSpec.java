package com.automation.api.client;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import net.serenitybdd.model.environment.EnvironmentSpecificConfiguration;
import net.thucydides.model.environment.SystemEnvironmentVariables;

/**
 * Request settings shared by every API class: base URL of the selected environment and JSON content type.
 * Also holds the longest time an answer may take in the selected environment.
 */
public final class ApiSpec {

    public static final RequestSpecification REQUEST = new RequestSpecBuilder()
            .setBaseUri(baseUrl())
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON)
            .build();

    public static final long MAX_RESPONSE_MS = Long.parseLong(setting("api.max.response.ms"));

    /** Environment selected with -Denvironment=<name>, "default" without it. */
    public static final String ENVIRONMENT =
            SystemEnvironmentVariables.currentEnvironmentVariables().getProperty("environment", "default");

    private ApiSpec() {}

    private static String baseUrl() {
        return setting("api.base.url");
    }

    private static String setting(String name) {
        return EnvironmentSpecificConfiguration.from(SystemEnvironmentVariables.currentEnvironmentVariables())
                .getProperty(name);
    }
}
