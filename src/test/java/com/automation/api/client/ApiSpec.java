package com.automation.api.client;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import net.serenitybdd.model.environment.EnvironmentSpecificConfiguration;
import net.thucydides.model.environment.SystemEnvironmentVariables;

/**
 * Request settings shared by every API class: base URL of the selected environment and JSON content type.
 */
public final class ApiSpec {

    public static final RequestSpecification REQUEST = new RequestSpecBuilder()
            .setBaseUri(baseUrl())
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON)
            .build();

    private ApiSpec() {
    }

    private static String baseUrl() {
        return EnvironmentSpecificConfiguration.from(SystemEnvironmentVariables.currentEnvironmentVariables())
                .getProperty("api.base.url");
    }
}
