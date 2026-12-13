package com.api.base;

import org.openqa.selenium.WebDriver;

public class BaseUtility {

    public static WebDriver driver;

    public static void setUtilityDriver(WebDriver driver) {
        BaseUtility.driver = driver;
    }
}
