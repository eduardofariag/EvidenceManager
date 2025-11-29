package com.eduardograngeiro.evidence;

// Imports do iText (PDF)
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

// Imports do Apache POI (Word)
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.*;

// Imports do Selenium
import org.openqa.selenium.*;

// Imports do AShot
import ru.yandex.qatools.ashot.AShot;
import ru.yandex.qatools.ashot.Screenshot;
import ru.yandex.qatools.ashot.shooting.ShootingStrategies;

// Imports padrão Java
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

public class EvidenceManager {

    public enum EvidenceType {
        COMPLETE,
        FAILURE_ONLY
    }

    public enum OutputFormat {
        WORD,
        PDF
    }

    private final WebDriver driver;
    private final String outputDir;
    private final EvidenceType evidenceType;
    private final OutputFormat outputFormat;
    private XWPFDocument wordDoc;
    private com.itextpdf.text.Document pdfDoc;
    private PdfWriter pdfWriter;
    private final String testName;
    private int stepCounter = 0;
    private boolean testFailed = false;
    private final String projectPath;

    public EvidenceManager(WebDriver driver, String testName, EvidenceType evidenceType,
                           OutputFormat outputFormat, String projectPath) {
        this.driver = driver;
        this.testName = testName;
        this.evidenceType = evidenceType;
        this.outputFormat = outputFormat;
        this.projectPath = projectPath;

        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
        this.outputDir = "evidence/" + testName + "_" + timestamp;
        try {
            Files.createDirectories(Paths.get(outputDir));
        } catch (IOException e) {
            throw new RuntimeException("Não foi possível criar diretório para evidências", e);
        }

        initDocument();
    }

    private void initDocument() {
        try {
            if (outputFormat == OutputFormat.WORD) {
                wordDoc = new XWPFDocument();
                createWordCover();

                XWPFParagraph pageBreak = wordDoc.createParagraph();
                pageBreak.setPageBreak(true);

                XWPFParagraph testInfo = wordDoc.createParagraph();
                testInfo.setAlignment(ParagraphAlignment.LEFT);
                XWPFRun testInfoRun = testInfo.createRun();
                testInfoRun.setText("Teste: " + testName);
                testInfoRun.setBold(true);
                testInfoRun.setFontSize(12);

                XWPFParagraph dateTime = wordDoc.createParagraph();
                XWPFRun dateTimeRun = dateTime.createRun();
                dateTimeRun.setText("Data/Hora: " + new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));

                wordDoc.createParagraph();
            } else {
                pdfDoc = new com.itextpdf.text.Document(PageSize.A4);
                pdfWriter = PdfWriter.getInstance(pdfDoc, new FileOutputStream(outputDir + "/evidence.pdf"));
                pdfDoc.open();

                createPdfCover();
                pdfDoc.newPage();

                com.itextpdf.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
                Paragraph testInfo = new Paragraph("Teste: " + testName, titleFont);
                pdfDoc.add(testInfo);

                com.itextpdf.text.Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
                Paragraph dateTime = new Paragraph("Data/Hora: " +
                    new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()), normalFont);
                pdfDoc.add(dateTime);

                pdfDoc.add(new Paragraph(" "));
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao inicializar documento", e);
        }
    }

    private void createWordCover() throws Exception {
        XWPFParagraph titleParagraph = wordDoc.createParagraph();
        titleParagraph.setAlignment(ParagraphAlignment.CENTER);
        titleParagraph.setSpacingAfter(1000);

        XWPFRun titleRun = titleParagraph.createRun();
        titleRun.setText("EVIDÊNCIA DE EXECUÇÃO DE TESTES");
        titleRun.setBold(true);
        titleRun.setFontSize(24);
        titleRun.setFontFamily("Arial");
        titleRun.addBreak();

        XWPFParagraph logoParagraph = wordDoc.createParagraph();
        logoParagraph.setAlignment(ParagraphAlignment.CENTER);

        String logo1Path = projectPath + "/img/logo1.png";
        File logo1File = new File(logo1Path);
        if (logo1File.exists()) {
            XWPFRun logoRun1 = logoParagraph.createRun();
            FileInputStream logoStream1 = new FileInputStream(logo1Path);
            logoRun1.addPicture(
                logoStream1,
                XWPFDocument.PICTURE_TYPE_PNG,
                "logo1.png",
                Units.toEMU(200),
                Units.toEMU(100)
            );
            logoStream1.close();
            logoRun1.addTab();
            logoRun1.addTab();
        }

        String logo2Path = projectPath + "/img/logo2.png";
        File logo2File = new File(logo2Path);
        if (logo2File.exists()) {
            XWPFRun logoRun2 = logoParagraph.createRun();
            FileInputStream logoStream2 = new FileInputStream(logo2Path);
            logoRun2.addPicture(
                logoStream2,
                XWPFDocument.PICTURE_TYPE_PNG,
                "logo2.png",
                Units.toEMU(200),
                Units.toEMU(100)
            );
            logoStream2.close();
        }

        XWPFParagraph footerParagraph = wordDoc.createParagraph();
        footerParagraph.setAlignment(ParagraphAlignment.CENTER);
        footerParagraph.setSpacingBefore(3000);

        XWPFRun footerRun = footerParagraph.createRun();
        footerRun.setText("Data: " + new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
        footerRun.setFontSize(12);
        footerRun.addBreak();
        footerRun.setText("Hora: " + new SimpleDateFormat("HH:mm:ss").format(new Date()));
    }

    private void createPdfCover() throws Exception {
        com.itextpdf.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24);
        Paragraph title = new Paragraph("EVIDÊNCIA DE EXECUÇÃO DE TESTES", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(50);
        pdfDoc.add(title);

        String logo1Path = projectPath + "/img/logo1.png";
        String logo2Path = projectPath + "/img/logo2.png";

        File logo1File = new File(logo1Path);
        File logo2File = new File(logo2Path);

        if (logo1File.exists() && logo2File.exists()) {
            PdfPTable logoTable = new PdfPTable(2);
            logoTable.setWidthPercentage(80);
            logoTable.setSpacingBefore(30);
            logoTable.setSpacingAfter(30);

            com.itextpdf.text.Image logo1 = com.itextpdf.text.Image.getInstance(logo1Path);
            logo1.scaleToFit(200, 100);
            PdfPCell cell1 = new PdfPCell(logo1);
            cell1.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell1.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
            logoTable.addCell(cell1);

            com.itextpdf.text.Image logo2 = com.itextpdf.text.Image.getInstance(logo2Path);
            logo2.scaleToFit(200, 100);
            PdfPCell cell2 = new PdfPCell(logo2);
            cell2.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell2.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
            logoTable.addCell(cell2);

            pdfDoc.add(logoTable);
        } else {
            pdfDoc.add(new Paragraph(" "));
            pdfDoc.add(new Paragraph(" "));
        }

        com.itextpdf.text.Font dateFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
        Paragraph dateInfo = new Paragraph();
        dateInfo.setAlignment(Element.ALIGN_CENTER);
        dateInfo.setSpacingBefore(100);
        dateInfo.add(new Chunk("Data: " + new SimpleDateFormat("dd/MM/yyyy").format(new Date()), dateFont));
        dateInfo.add(Chunk.NEWLINE);
        dateInfo.add(new Chunk("Hora: " + new SimpleDateFormat("HH:mm:ss").format(new Date()), dateFont));
        pdfDoc.add(dateInfo);
    }

    public void addSuccessStep(String description, WebElement element) {
        if (evidenceType == EvidenceType.COMPLETE) {
            try {
                captureScreenshotWithHighlight(element, description, null);
            } catch (Exception e) {
                System.err.println("Erro ao capturar evidência: " + e.getMessage());
            }
        }
    }

    public void addFailureStep(String description, WebElement element, Throwable error) {
        testFailed = true;
        try {
            captureScreenshotWithHighlight(element, description + " [FALHA]", error);
        } catch (Exception e) {
            System.err.println("Erro ao capturar evidência de falha: " + e.getMessage());
        }
    }

    private void captureScreenshotWithHighlight(WebElement element, String stepDescription, Throwable error) 
            throws IOException, DocumentException, InvalidFormatException {
        stepCounter++;

        if (element != null) {
            try {
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
                Thread.sleep(500);
            } catch (Exception e) {
                // Ignora erro de scroll
            }
        }

        Screenshot screenshot = new AShot()
                .shootingStrategy(ShootingStrategies.viewportPasting(1000))
                .takeScreenshot(driver);
        BufferedImage image = screenshot.getImage();

        if (element != null) {
            try {
                String originalStyle = element.getAttribute("style");

                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].setAttribute('style', arguments[1]);",
                        element,
                        "border: 3px solid red; " + (originalStyle != null ? originalStyle : ""));

                screenshot = new AShot()
                        .shootingStrategy(ShootingStrategies.viewportPasting(1000))
                        .takeScreenshot(driver);
                image = screenshot.getImage();

                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].setAttribute('style', arguments[1]);",
                        element,
                        originalStyle != null ? originalStyle : "");
            } catch (Exception e) {
                System.err.println("Erro ao destacar elemento: " + e.getMessage());
            }
        }

        String imageFileName = String.format("%s/step_%03d.png", outputDir, stepCounter);
        ImageIO.write(image, "PNG", new File(imageFileName));

        if (outputFormat == OutputFormat.WORD) {
            addToWordDoc(imageFileName, stepDescription, error);
        } else {
            addToPdfDoc(imageFileName, stepDescription, error);
        }
    }

    private void addToWordDoc(String imageFileName, String stepDescription, Throwable error) 
            throws IOException, InvalidFormatException {
        XWPFParagraph paragraph = wordDoc.createParagraph();
        paragraph.setSpacingBefore(300);
        XWPFRun run = paragraph.createRun();
        run.setText("Passo " + stepCounter + ": " + stepDescription);
        run.setBold(true);
        run.setFontSize(12);
        run.addBreak();

        FileInputStream imageStream = new FileInputStream(imageFileName);
        run.addPicture(
            imageStream,
            XWPFDocument.PICTURE_TYPE_PNG,
            imageFileName,
            Units.toEMU(500),
            Units.toEMU(300)
        );
        imageStream.close();

        if (error != null) {
            XWPFParagraph errorParagraph = wordDoc.createParagraph();
            errorParagraph.setSpacingBefore(200);
            XWPFRun errorRun = errorParagraph.createRun();
            errorRun.setText("Erro: " + error.getClass().getName());
            errorRun.setColor("FF0000");
            errorRun.setBold(true);
            errorRun.addBreak();

            XWPFRun errorMessageRun = errorParagraph.createRun();
            errorMessageRun.setText(error.getMessage());
            errorMessageRun.setColor("FF0000");

            XWPFParagraph stackParagraph = wordDoc.createParagraph();
            XWPFRun stackRun = stackParagraph.createRun();
            stackRun.setText("Stack Trace:");
            stackRun.addBreak();

            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            error.printStackTrace(pw);

            stackRun.setText(sw.toString());
            stackRun.setFontSize(8);
        }
    }

    private void addToPdfDoc(String imageFileName, String stepDescription, Throwable error) 
            throws IOException, DocumentException {
        com.itextpdf.text.Font stepFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Paragraph stepParagraph = new Paragraph("Passo " + stepCounter + ": " + stepDescription, stepFont);
        stepParagraph.setSpacingBefore(20);
        pdfDoc.add(stepParagraph);

        com.itextpdf.text.Image image = com.itextpdf.text.Image.getInstance(imageFileName);
        image.scaleToFit(500, 300);
        pdfDoc.add(image);

        if (error != null) {
            com.itextpdf.text.Font errorFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, com.itextpdf.text.Font.NORMAL, BaseColor.RED);
            Paragraph errorParagraph = new Paragraph("Erro: " + error.getClass().getName(), errorFont);
            errorParagraph.setSpacingBefore(10);
            pdfDoc.add(errorParagraph);

            com.itextpdf.text.Font errorMessageFont = FontFactory.getFont(FontFactory.HELVETICA, 10, com.itextpdf.text.Font.NORMAL, BaseColor.RED);
            Paragraph errorMessageParagraph = new Paragraph(error.getMessage(), errorMessageFont);
            pdfDoc.add(errorMessageParagraph);

            com.itextpdf.text.Font stackFont = FontFactory.getFont(FontFactory.COURIER, 8);
            Paragraph stackTitle = new Paragraph("Stack Trace:", stackFont);
            stackTitle.setSpacingBefore(10);
            pdfDoc.add(stackTitle);

            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            error.printStackTrace(pw);

            Paragraph stackParagraph = new Paragraph(sw.toString(), stackFont);
            pdfDoc.add(stackParagraph);
        }
    }

    public String saveEvidence() {
        String outputFile;

        if (evidenceType == EvidenceType.FAILURE_ONLY && !testFailed) {
            System.out.println("Não houve falhas. Nenhuma evidência gerada.");
            return null;
        }

        try {
            if (outputFormat == OutputFormat.WORD) {
                outputFile = outputDir + "/evidence.docx";
                FileOutputStream out = new FileOutputStream(outputFile);
                wordDoc.write(out);
                out.close();
                System.out.println("Evidência Word salva em: " + outputFile);
            } else {
                outputFile = outputDir + "/evidence.pdf";
                pdfDoc.close();
                System.out.println("Evidência PDF salva em: " + outputFile);
            }
            return outputFile;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao salvar evidência", e);
        }
    }
}