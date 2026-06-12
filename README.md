# rebp-qaa-cotador-residencial-web

Framework de automação de testes web utilizando Selenium, Cucumber e JUnit 5, com arquitetura Page Object Model (POM) e geração automática de relatórios em PDF.

---

## Pré-requisitos

- Java 21+
- Maven 3.8+
- Google Chrome, Firefox ou Microsoft Edge instalado

---

## Estrutura do Projeto

```
qaa-automcao/
├── pom.xml
├── .gitignore
├── README.md
├── test-results/                          ← relatórios gerados após execução
│   ├── .gitkeep
│   ├── [PASSED/FAILED] data - Cenario.pdf
│   ├── cucumber-report.html
│   ├── cucumber-report.json
│   └── junit-report.xml
├── src/
│   ├── libs/
│   │   ├── framework-aut-relatorios-4.0.2.jar
│   │   └── framework-aut-variaveis-2.0.0-jar-with-dependencies.jar
│   ├── main/java/com/automation/
│   │   ├── browser/
│   │   │   ├── IBrowser.java
│   │   │   ├── GoogleChrome.java
│   │   │   ├── Firefox.java
│   │   │   └── Edge.java
│   │   ├── config/
│   │   │   └── ConfigLoader.java
│   │   ├── elements/
│   │   │   └── LoginElements.java
│   │   ├── pages/
│   │   │   ├── BasePage.java
│   │   │   └── LoginPage.java
│   │   └── utils/
│   │       ├── DriverFactory.java
│   │       ├── Utils.java
│   │       └── WaitUtils.java
│   └── test/
│       ├── java/com/automation/
│       │   ├── hooks/
│       │   │   └── Hooks.java
│       │   ├── runners/
│       │   │   └── RunTest.java
│       │   ├── steps/
│       │   │   └── LoginSteps.java
│       │   └── utils/
│       │       └── PdfMoverPlugin.java
│       └── resources/
│           ├── config/
│           │   ├── config.properties
│           │   └── variaveis.properties
│           └── features/
│               └── login.feature
```

---

## Dependências principais (`pom.xml`)

| Dependência | Versão | Descrição |
|---|---|---|
| `selenium-java` | 4.32.0 | WebDriver para automação de browser |
| `webdrivermanager` | 6.3.2 | Gerenciamento automático de drivers |
| `cucumber-java` | 7.11.0 | Suporte a BDD com Gherkin |
| `cucumber-junit` | 7.11.0 | Integração Cucumber + JUnit |
| `junit` | 4.13.2 | Framework de testes |
| `logback-classic` | 1.5.18 | Provider SLF4J para logging |
| `itextpdf` | 5.5.13.4 | Geração de PDF (dependência transitiva do framework interno) |
| `framework-aut-relatorios` | 4.0.2 | JAR interno — geração de relatórios PDF de evidência |
| `framework-aut-variaveis` | 2.0.0 | JAR interno — gerenciamento de variáveis de automação |

---

## Configuração

### `src/test/resources/config/config.properties`

```properties
# URL da aplicação
base.url=https://url-da-aplicacao

# Navegador: Chrome | Firefox | Edge
browser=Chrome
headless=false

# Timeouts (segundos)
default.timeout=60
short.timeout=60
long.timeout=60
loading.timeout=60
retry.wait.timeout=30
optional.field.timeout=3

# Sleeps AJAX (milissegundos)
ajax.scroll.sleep.ms=500
ajax.js.execution.sleep.ms=1000
ajax.completion.sleep.ms=1000

# Docker / Selenium Grid
use.docker=false
selenium.hub.url=

# Proxy
proxy.pac.url=http://proxycfg.bradseg.com.br/iea/proxybseg.pac

# Download
download.path=test-results/downloads

# Driver local (opcional — usado quando WebDriverManager não consegue baixar)
# Exemplo Mac/Linux: /usr/local/bin/
# Exemplo Windows:   C:/drivers/
driver.path=
```

### `src/test/resources/config/variaveis.properties`

Credenciais e dados sensíveis de ambiente. **Não versionar — nunca commitar com dados reais.**

```properties
login.userName=seu-usuario
login.password=sua-senha
```

---

## Descrição das Classes

### `src/main/java/com/automation/browser/`

#### `IBrowser.java`
Interface implementada por todos os browsers. Fornece detecção de sistema operacional e resolução do caminho do driver local.

| Método | Descrição |
|---|---|
| `getDriver()` | Retorna o `WebDriver` configurado |
| `getOsName()` | Retorna o nome do SO em lowercase |
| `isWindows()` / `isMac()` / `isLinux()` | Verifica o SO atual |
| `getDriverPathByOS(driverName)` | Resolve o caminho do driver conforme o SO e `driver.path` |

#### `GoogleChrome.java` / `Firefox.java` / `Edge.java`
Implementações do `IBrowser`. Cada uma configura as opções do browser, suporte a Grid via Docker e fallback automático para driver do PATH quando o WebDriverManager não consegue baixar.

---

### `src/main/java/com/automation/config/ConfigLoader.java`
Carrega `config.properties` e `variaveis.properties` no startup via bloco `static`. Expõe todos os valores como métodos estáticos tipados.

| Método | Descrição |
|---|---|
| `getBaseUrl()` | URL base (loga a URL ao acessar) |
| `getBrowser()` | Navegador configurado |
| `isHeadless()` | Modo headless |
| `getDefaultTimeout()` | Timeout padrão (s) |
| `getShortTimeout()` | Timeout curto (s) |
| `getLongTimeout()` | Timeout longo (s) |
| `getLoadingTimeout()` | Timeout de carregamento (s) |
| `getRetryWaitTimeout()` | Timeout entre tentativas (s) |
| `getOptionalFieldTimeout()` | Timeout para campos opcionais (s) |
| `getAjaxScrollSleepMs()` | Sleep após scroll AJAX (ms) |
| `getAjaxJsSleepMs()` | Sleep após execução JS (ms) |
| `getAjaxCompletionSleepMs()` | Sleep para conclusão AJAX (ms) |
| `useDocker()` | Execução via Selenium Grid |
| `getSeleniumHubUrl()` | URL do hub do Grid |
| `getDownloadPath()` | Diretório de download |
| `getDriverPath()` | Caminho do driver local |
| `getLoginUserName()` | Usuário (de variaveis.properties) |
| `getLoginPassword()` | Senha (de variaveis.properties) |

---

### `src/main/java/com/automation/utils/`

#### `DriverFactory.java`
Gerencia o ciclo de vida do `WebDriver` com `ThreadLocal` — garante isolamento entre threads em execução paralela.

| Método | Descrição |
|---|---|
| `initDriver(browser, headless)` | Cria o driver via `IBrowser` para `chrome`, `firefox` ou `edge` |
| `getDriver()` | Retorna o driver da thread atual |
| `quitDriver()` | Encerra o browser e limpa a thread |

#### `WaitUtils.java`
Encapsula o `WebDriverWait`. Recebe timeout em segundos no construtor.

| Método | Descrição |
|---|---|
| `waitForVisible(By)` | Aguarda elemento visível |
| `waitForClickable(By)` | Aguarda elemento clicável |
| `waitForInvisible(By)` | Aguarda elemento desaparecer |

#### `Utils.java`
Utilitários de evidência para Steps e Pages.

| Método | Descrição |
|---|---|
| `takeScreenshot(description)` | Captura screenshot e adiciona ao relatório PDF via `Report.add()` |

---

### `src/main/java/com/automation/elements/`

#### `LoginElements.java`
Mapeamento dos elementos da tela de login via `@FindBy`.

| Campo | Locator | Descrição |
|---|---|---|
| `txtUserID` | `id="txtUserID"` | Campo de usuário |
| `txtPassword` | `id="txtPassword"` | Campo de senha |
| `btnLogin` | `id="sub"` | Botão de login |
| `abaInicial` | `css="li[role='tab'][aria-label='Página inicial']"` | Aba da página inicial (validação pós-login) |

---

### `src/main/java/com/automation/pages/`

#### `BasePage.java`
Classe abstrata base para todas as Page Objects. Inicializa `WebDriver`, `WaitUtils` e `PageFactory` automaticamente. Expõe constantes de timeout e sleep lidas do `config.properties`.

| Constante | Fonte |
|---|---|
| `DEFAULT_TIMEOUT_SECONDS` | `default.timeout` |
| `SHORT_TIMEOUT_SECONDS` | `short.timeout` |
| `LONG_TIMEOUT_SECONDS` | `long.timeout` |
| `LOADING_TIMEOUT_SECONDS` | `loading.timeout` |
| `RETRY_WAIT_TIMEOUT_SECONDS` | `retry.wait.timeout` |
| `OPTIONAL_FIELD_TIMEOUT_SECONDS` | `optional.field.timeout` |
| `AJAX_SCROLL_SLEEP_MS` | `ajax.scroll.sleep.ms` |
| `AJAX_JS_EXECUTION_SLEEP_MS` | `ajax.js.execution.sleep.ms` |
| `AJAX_COMPLETION_SLEEP_MS` | `ajax.completion.sleep.ms` |

Métodos disponíveis para subclasses:

| Método | Descrição |
|---|---|
| `fillField(element, value, label)` | Aguarda visibilidade e preenche o campo |
| `clickElement(element)` | Aguarda visibilidade e clica |
| `waitVisibilityOf(element)` | Aguarda elemento ficar visível |
| `assertVisible(element, label)` | Aguarda visibilidade e valida que o elemento está exibido; lança `AssertionError` se não estiver |

#### `LoginPage.java`
Page Object da tela de login. Estende `BasePage`.

| Método | Descrição |
|---|---|
| `userName(value)` | Preenche o campo de usuário |
| `password(value)` | Preenche o campo de senha |
| `btnEfetuarLogin()` | Clica no botão de login |
| `validarAbaPaginaInicialPresente()` | Valida que a aba "Página inicial" está visível após login |

---

### `src/test/java/com/automation/hooks/`

#### `Hooks.java`
Executado automaticamente antes e depois de cada cenário Cucumber. Inclui logging estruturado de início/fim com duração do cenário.

| Hook | Ação |
|---|---|
| `@Before` | Loga início do cenário → inicializa o driver → navega para a URL base → executa `Report.init()` |
| `@AfterStep` | Verifica se o driver está ativo (`isDriverActive()`) → captura screenshot com `takeScreenshot()` → `Report.generatePDF()` parcial |
| `@After` | Captura screenshot se FALHOU → `Report.generatePDF()` final → encerra o driver → loga status, fim e duração |

Fluxo completo do relatório:
```
@Before    → Report.init(Platform.WEB)
@AfterStep → isDriverActive()           ← guard para evitar erro se driver já encerrou
           → takeScreenshot()           ← evidência adicionada via Report.add()
           → Report.generatePDF()       ← PDF parcial por step
@After     → takeScreenshot() [FAILED]
           → Report.generatePDF()       ← PDF final do cenário
           → DriverFactory.quitDriver()
```

---

### `src/test/java/com/automation/runners/`

#### `RunTest.java`
Ponto de entrada para execução dos testes. Usa JUnit 4 com `@RunWith(Cucumber.class)`.

| Configuração | Valor |
|---|---|
| `features` | `./src/test/resources/features` |
| `glue` | `com.automation.hooks`, `com.automation.steps` |
| `tags` | `@login` (configurável) |
| `plugin` | `pretty`, `junit`, `html`, `json`, `PdfMoverPlugin` |

---

### `src/test/java/com/automation/steps/`

#### `LoginSteps.java`
Step definitions do fluxo de login.

| Step | Anotação | Ação |
|---|---|---|
| `Realizar login ` | `@Given` | Preenche usuário, senha e clica em login usando credenciais do `variaveis.properties` |
| `devo ser redirecionado para a pagina inicial` | `@Then` | Valida que a aba "Página inicial" está visível após autenticação |

---

### `src/test/java/com/automation/utils/`

#### `PdfMoverPlugin.java`
Plugin Cucumber registrado no `RunTest`. Escuta o evento `TestRunFinished` e move todos os PDFs gerados de `src/test/resources/test-results/` para `test-results/` na raiz do projeto.

---

## Relatórios

Após a execução, todos os artefatos são salvos em `test-results/`:

| Arquivo | Descrição |
|---|---|
| `[PASSED] data - NomeCenario.pdf` | PDF com evidências (screenshots por step) |
| `[FAILED] data - NomeCenario.pdf` | PDF com evidências incluindo screenshot do erro |
| `cucumber-report.html` | Relatório visual do Cucumber |
| `cucumber-report.json` | Relatório JSON para integração com CI/CD |
| `junit-report.xml` | Relatório XML para integração com CI/CD |

---

## Executando os Testes

```bash
# Executar todos os testes
mvn test

# Executar por tag específica
mvn test -Dcucumber.filter.tags="@login"

# Executar em modo headless
mvn test -Dheadless=true
```

---

## Adicionando Novos Testes

1. Crie o arquivo `.feature` em `src/test/resources/features/`
2. Crie a classe de elementos em `src/main/java/com/automation/elements/` com `@FindBy`
3. Crie a Page Object em `src/main/java/com/automation/pages/` estendendo `BasePage`
4. Crie os step definitions em `src/test/java/com/automation/steps/`
5. Adicione a tag do novo cenário em `RunTest.java` se necessário

```gherkin
@minha-tag
Feature: Nome da Funcionalidade

  Scenario: Nome do Cenário
    Given passo inicial
    When ação do usuário
    Then resultado esperado
```

---

## Histórico de Atualizações

| Versão | Data | Autor | Descrição |
|--------|---|-------|---|
| 1.0.0  | 2026-06-11 | elton | Primeira implementação do chassis de automação  — login com validação de redirecionamento, geração de relatórios PDF por step, suporte a Chrome/Firefox/Edge, configuração via properties e integração com frameworks internos de relatórios e variáveis |
