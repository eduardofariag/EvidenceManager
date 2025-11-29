package com.eduardograngeiro;


import com.eduardograngeiro.evidence.EvidenceManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.io.File;

/**
 * Exemplo de teste usando o EvidenceManager
 */
public class ExampleTest {

    public enum BrowserType {
        CHROME,
        EDGE
    }

    public static void main(String[] args) {
        // Escolha o navegador aqui
        BrowserType browserType = BrowserType.EDGE; // BrowserType.EDGE ou  BrowserType.CHROME

        // Configuração do driver
        WebDriver driver = setupDriver(browserType);

        // Caminho do projeto para localizar as imagens de logo
        String projectPath = System.getProperty("user.dir");

        // Inicializa o gerenciador de evidências
        EvidenceManager evidence = new EvidenceManager(
            driver,
            "Login_Test",
            EvidenceManager.EvidenceType.COMPLETE,
            EvidenceManager.OutputFormat.WORD,
            projectPath
        );

        try {
            // Abre a página de login do Google
            driver.get("https://accounts.google.com");

            // Captura evidência da tela de login
            WebElement emailField = driver.findElement(By.id("identifierId"));
            evidence.addSuccessStep("Tela de login carregada", emailField);

            // Preenche o campo de email
            emailField.sendKeys("teste@gmail.com");
            evidence.addSuccessStep("Preenchimento do campo de email", emailField);

            // Clica no botão próximo
            WebElement nextButton = driver.findElement(By.xpath("//span[text()='Próxima']"));
            nextButton.click();

            // Espera um pouco para a página carregar
            Thread.sleep(2000);

            // Tenta encontrar o campo de senha (que deve existir)
            WebElement passwordField = driver.findElement(By.name("password"));
            evidence.addSuccessStep("Campo de senha exibido", passwordField);

            // Preenche o campo de senha
            passwordField.sendKeys("senha123");
            evidence.addSuccessStep("Preenchimento do campo de senha", passwordField);

            // Força uma falha para demonstração
            try {
                WebElement nonExistentElement = driver.findElement(By.id("elemento-inexistente"));
                nonExistentElement.click();
            } catch (Exception e) {
                evidence.addFailureStep("Tentativa de clicar em elemento inexistente", null, e);
            }

        } catch (Exception e) {
            // Em caso de falha não capturada anteriormente
            evidence.addFailureStep("Falha não esperada no teste", null, e);
        } finally {
            // Salva o documento de evidência
            String evidencePath = evidence.saveEvidence();
            if (evidencePath != null) {
                System.out.println("Evidência salva em: " + evidencePath);
            }

            // Fecha o navegador
            driver.quit();
        }
    }

    /**
     * Configura o WebDriver baseado no tipo de navegador escolhido
     * @param browserType Tipo de navegador (CHROME ou EDGE)
     * @return WebDriver configurado
     */
    private static WebDriver setupDriver(BrowserType browserType) {
        String projectPath = System.getProperty("user.dir");
        String driversPath = projectPath + File.separator + "src" + File.separator + 
                            "main" + File.separator + "resources" + File.separator + "drivers";

        WebDriver driver;

        switch (browserType) {
            case CHROME:
                String chromeDriverPath = driversPath + File.separator + "chrome" + File.separator;

                // Detecta o sistema operacional e define o executável correto
                String os = System.getProperty("os.name").toLowerCase();
                if (os.contains("win")) {
                    chromeDriverPath += "chromedriver.exe";
                } else if (os.contains("mac")) {
                    chromeDriverPath += "chromedriver";
                } else {
                    chromeDriverPath += "chromedriver";
                }

                System.setProperty("webdriver.chrome.driver", chromeDriverPath);

                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--start-maximized");
                chromeOptions.addArguments("--disable-blink-features=AutomationControlled");
                driver = new ChromeDriver(chromeOptions);
                break;

            case EDGE:
                String edgeDriverPath = driversPath + File.separator + "edge" + File.separator;

                // Detecta o sistema operacional e define o executável correto
                String osEdge = System.getProperty("os.name").toLowerCase();
                if (osEdge.contains("win")) {
                    edgeDriverPath += "msedgedriver.exe";
                } else if (osEdge.contains("mac")) {
                    edgeDriverPath += "msedgedriver";
                } else {
                    edgeDriverPath += "msedgedriver";
                }

                System.setProperty("webdriver.edge.driver", edgeDriverPath);

                EdgeOptions edgeOptions = new EdgeOptions();
                edgeOptions.addArguments("--start-maximized");
                edgeOptions.addArguments("--disable-blink-features=AutomationControlled");
                driver = new EdgeDriver(edgeOptions);
                break;

            default:
                throw new IllegalArgumentException("Tipo de navegador não suportado: " + browserType);
        }

        return driver;
    }
}