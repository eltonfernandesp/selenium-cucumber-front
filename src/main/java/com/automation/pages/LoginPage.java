package com.automation.pages;

import com.automation.elements.LoginElements;
import org.openqa.selenium.support.PageFactory;

public class LoginPage extends BasePage {

    private final LoginElements elements;

    public LoginPage() {
        elements = new LoginElements();
        PageFactory.initElements(driver, elements);
    }

    public void userName(String userName) {
        fillField(elements.txtUserID, userName, "Username");
    }

    public void password(String txtPassword) {
        fillField(elements.txtPassword, txtPassword, "Password");
    }

    public void btnEfetuarLogin(){
      clickElement(elements.btnLogin);
    }

    public void validarAbaPaginaInicialPresente() {
        assertVisible(elements.abaInicial, "Aba 'Página inicial'");
    }

}
