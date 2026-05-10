package qa.guru.ass;

import com.codeborne.pdftest.PDF;
import com.codeborne.xlstest.XLS;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencsv.CSVReader;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import qa.guru.ass.model.Profile;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import static com.codeborne.pdftest.PDF.containsText;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.*;


public class ParsingFilesZip {

    private ClassLoader cl = ParsingFilesZip.class.getClassLoader();
    private static final ObjectMapper mapper = new ObjectMapper();

    private static final String ZIP_NAME = "different_files.zip";
    private static final String PDF_FILENAME = "file-pdf.pdf";
    private static final String XLS_FILENAME = "running_events.xls";
    private static final String CSV_FILENAME = "distance.csv";
    private static final String JSON_FILENAME = "profile.json";

    @DisplayName("Чтение и проверка содержимого PDF-файла в zip-архиве")
    @Test
    void testPdfContentInZip() throws Exception {
        try (ZipInputStream zis = new ZipInputStream(
                cl.getResourceAsStream(ZIP_NAME)
        )) {
            ZipEntry entry;
            boolean pdfFound = false;

            while ((entry = zis.getNextEntry()) != null) {
                if (entry.getName().equals(PDF_FILENAME)) {
                    pdfFound = true;

                    PDF pdf = new PDF(zis);
                    assertThat(pdf, containsText("Отлично!"));
                }
            }
            assertTrue(pdfFound, PDF_FILENAME + " не найден в архиве");
        }
    }

    @DisplayName("Чтение и проверка содержимого XLS-файла в zip-архиве")
    @Test
    void testXlsContentInZip() throws Exception {
        try (ZipInputStream zis = new ZipInputStream(
                cl.getResourceAsStream(ZIP_NAME)
        )) {
            ZipEntry entry;
            boolean pdfFound = false;

            while ((entry = zis.getNextEntry()) != null) {
                if (entry.getName().equals(XLS_FILENAME)) {
                    pdfFound = true;

                    XLS xls = new XLS(zis);
                    String actualValue = xls.excel.getSheetAt(0).getRow(2).getCell(0).getStringCellValue();
                    assertTrue(actualValue.contains("Челябинский марафон"));
                }
            }
            assertTrue(pdfFound, XLS_FILENAME + " не найден в архиве");
        }
    }

    @DisplayName("Чтение и проверка содержимого CSV-файла в zip-архиве")
    @Test
    void testCsvContentInZip() throws Exception {
        try (ZipInputStream zis = new ZipInputStream(
                cl.getResourceAsStream(ZIP_NAME)
        )) {
            ZipEntry entry;
            boolean pdfFound = false;

            while ((entry = zis.getNextEntry()) != null) {
                if (entry.getName().equals(CSV_FILENAME)) {
                    pdfFound = true;

                    CSVReader csvReader = new CSVReader(new InputStreamReader(zis));
                    List<String[]> data = csvReader.readAll();
                    Assertions.assertEquals(2, data.size());
                    Assertions.assertArrayEquals(
                            new String[]{"Марафон", "42 км"},
                            data.get(0)
                    );
                    Assertions.assertArrayEquals(
                            new String[]{"Полумарафон", "21 км"},
                            data.get(1)
                    );
                }
            }
            assertTrue(pdfFound, CSV_FILENAME + " не найден в архиве");
        }
    }

    @DisplayName("Разбор JSON-файла библиотекой Jackson")
    @Test
    void testJsonContent() throws Exception {
        try (Reader reader = new InputStreamReader(
                cl.getResourceAsStream(JSON_FILENAME)
        )) {
            Profile actual = mapper.readValue(reader, Profile.class);
            assertEquals("user12345", actual.getUserId());
            assertEquals("ass", actual.getUsername());
            assertEquals("ass@gmail.com", actual.getEmail());
            assertEquals("dark", actual.getPreferences().getTheme());
            assertEquals("ru", actual.getPreferences().getLanguage());
            assertEquals(40, actual.getNotifications().get(0).getId());
            assertEquals("info", actual.getNotifications().get(0).getType());
            assertEquals("Добро пожаловать в ваш личный кабинет!",
                    actual.getNotifications().get(0).getMessage());
        }
    }
}
