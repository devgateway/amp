package org.dgfoundation.amp.export;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Random;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.TableRowAlign;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.junit.jupiter.api.Test;
import org.openxmlformats.schemas.officeDocument.x2006.sharedTypes.STOnOff1;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTHMerge;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STMerge;

/**
 * Guards the POI features that AMP's exports rely on.
 */
public class PoiExportTest {

    private static final int WORKBOOKS = 50;
    private static final int ROWS = 200;

    /**
     * POI 3.14 failed here on newer JDKs, but only for some contents and only when java.base/java.io is open,
     * as it is in Tomcat. So write many different workbooks.
     */
    @Test
    public void streamedWorkbooksCanBeWrittenAndReadBack() throws IOException {
        Random random = new Random(1);
        for (int w = 0; w < WORKBOOKS; w++) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            String last = null;
            try (SXSSFWorkbook workbook = new SXSSFWorkbook(-1)) {
                Sheet sheet = workbook.createSheet("Report");
                for (int r = 0; r < ROWS; r++) {
                    Row row = sheet.createRow(r);
                    last = Long.toHexString(random.nextLong());
                    row.createCell(0).setCellValue(last);
                    row.createCell(1).setCellValue(random.nextDouble());
                }
                workbook.write(out);
            }
            try (XSSFWorkbook read = new XSSFWorkbook(new ByteArrayInputStream(out.toByteArray()))) {
                assertEquals(last, read.getSheetAt(0).getRow(ROWS - 1).getCell(0).getStringCellValue());
            }
        }
    }

    /** These low-level classes are only in the small POI schema jar because POI uses them too. */
    @Test
    public void wordTableFeaturesAreAvailable() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (XWPFDocument document = new XWPFDocument()) {
            XWPFTable table = document.createTable(1, 2);
            table.setTableAlignment(TableRowAlign.CENTER);
            table.getCTTbl().getTblPr().addNewBidiVisual().setVal(STOnOff1.ON);
            CTHMerge merge = CTHMerge.Factory.newInstance();
            merge.setVal(STMerge.RESTART);
            table.getRow(0).getCell(0).getCTTc().addNewTcPr().setHMerge(merge);
            table.getRow(0).getCell(0).setText("AMP");
            document.write(out);
        }
        try (XWPFDocument read = new XWPFDocument(new ByteArrayInputStream(out.toByteArray()))) {
            XWPFTable table = read.getTables().get(0);
            assertEquals(TableRowAlign.CENTER, table.getTableAlignment());
            assertEquals("AMP", table.getRow(0).getCell(0).getText());
        }
    }
}
