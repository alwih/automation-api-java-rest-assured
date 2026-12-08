package com.automation.api.runners;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * Runs every feature under src/test/resources/features on the Cucumber engine.
 * Glue, plugins and naming are set in junit-platform.properties.
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features")
public class CucumberTestSuite {
}
