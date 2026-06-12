package com.automation.elements;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class LoginElements {

    @FindBy(id = "txtUserID")
    public WebElement txtUserID;

    @FindBy(id = "txtPassword")
    public WebElement txtPassword;

    @FindBy(id = "sub")
    public WebElement btnLogin;

    @FindBy(css = "li[role='tab'][aria-label='Página inicial']")
    public WebElement abaInicial;
}
