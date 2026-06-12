package com.automation.steps;

import com.automation.config.ConfigLoader;
import com.automation.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

public class LoginSteps {

    private final LoginPage loginPage = new LoginPage();

    @Given("Realizar login pega")
    public void realizarLoginPega() {
        loginPage.userName(ConfigLoader.getLoginUserName());
        loginPage.password(ConfigLoader.getLoginPassword());
        loginPage.btnEfetuarLogin();
    }

    @Then("devo ser redirecionado para a pagina inicial")
    public void devoSerRedirecionadoParaAPaginaInicial() {
        loginPage.validarAbaPaginaInicialPresente();
    }
}
