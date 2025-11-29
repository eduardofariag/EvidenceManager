# Drivers para Selenium

Esta pasta contém os drivers necessários para o Selenium funcionar com diferentes navegadores.

## Estrutura

drivers/ ├── chrome/ │ └── chromedriver.exe (ou chromedriver para Linux/Mac) └── edge/ └── msedgedriver.exe (ou msedgedriver para Linux/Mac)

## Como baixar os drivers

### Chrome Driver
1. Acesse [ChromeDriver Downloads](https://chromedriver.chromium.org/downloads)
2. Baixe a versão compatível com seu navegador Chrome
3. Extraia o arquivo e coloque-o na pasta `chrome/`

### Edge Driver
1. Acesse [Microsoft Edge WebDriver](https://developer.microsoft.com/en-us/microsoft-edge/tools/webdriver/)
2. Baixe a versão compatível com seu navegador Edge
3. Extraia o arquivo e coloque-o na pasta `edge/`

## Observações

- Os drivers devem ser compatíveis com a versão do navegador instalada no seu sistema
- Em sistemas Linux/Mac, certifique-se de que os drivers têm permissão de execução (`chmod +x chromedriver`)