package org.example;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.*;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;

import static org.example.OzRecord.FMT;

public class OzExcelStore {
    private static final String FILE = "oz.xlsx";
    private final Map<String, OzRecord> records = new LinkedHashMap<>();

    /** Полный сброс: чистим память и удаляем файл */
    public void reset() {
        records.clear();
        File file = new File(FILE);
        if (file.exists()) {
            boolean deleted = file.delete();
            if (!deleted) {
                System.out.println("Не удалось удалить " + FILE
                        + " — возможно, файл открыт в Excel");
            }
        }
        // Создаём пустую таблицу с шапкой, чтобы файл сразу был валидным
        save();
        System.out.println("Таблица сброшена");
    }

    // Читаем существующий файл при старте, чтобы не потерять историю
    public void load() {
        File file = new File(FILE);
        if (!file.exists()) return;
        try (XSSFWorkbook wb = new XSSFWorkbook(new FileInputStream(file))) {
            Sheet sheet = wb.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                LocalDateTime time = LocalDateTime.now(); // запасное значение, если в файле пусто
                Cell timeCell = row.getCell(1);
                if (timeCell != null && timeCell.getCellType() == CellType.STRING) {
                    String raw = timeCell.getStringCellValue().trim();
                    if (!raw.isEmpty()) {
                        try {
                            time = LocalDateTime.parse(raw, FMT);
                        } catch (Exception e) {
                            Logger.getLogger(OzExcelStore.class.getName()).info(e.getMessage());
                        }
                    }
                }

                OzRecord r = new OzRecord(
                        cellString(row.getCell(2)),
                        cellString(row.getCell(3)),
                        cellString(row.getCell(4)),
                        (int) row.getCell(5).getNumericCellValue(),
                        (int) row.getCell(6).getNumericCellValue(),
                        time);

                records.merge(r.key(), r, (old, add) -> {
                    old.add(add.getRashodPodano(),
                            add.getRashodFact(),
                            add.getLastUpdated());
                    return old;
                });
            }
        } catch (IOException e) {
            Logger.getLogger(OzExcelStore.class.getName()).info(e.getMessage());
        }
    }

    // Главная операция: добавить или просуммировать, затем сохранить
    public void add(OzRecord incoming) {
        records.merge(incoming.key(), incoming, (old, add) -> {
            old.add(add.getRashodPodano(),
                    add.getRashodFact(),
                    add.getLastUpdated());
            return old;
        });
        save();
    }

    private void save() {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Отчёт");
            String[] headers = {"№","Время","Позывной", "Цель", "Снаряд", "Подано", "Фактически"};

            // Создаем стиль для данных
            Font dataFont = wb.createFont();
            dataFont.setFontHeightInPoints((short) 16);
            dataFont.setFontName("Bahnschrift Light");

            CellStyle dataCellStyle = wb.createCellStyle();
            dataCellStyle.setFont(dataFont);
            dataCellStyle.setAlignment(HorizontalAlignment.CENTER);
            dataCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            dataCellStyle.setBorderTop(BorderStyle.THIN);
            dataCellStyle.setBorderBottom(BorderStyle.THIN);
            dataCellStyle.setBorderLeft(BorderStyle.THIN);
            dataCellStyle.setBorderRight(BorderStyle.THIN);

            // Стиль шапки: та же центровка и рамки, но жирный шрифт и повыше строка
            Font headerFont = wb.createFont();
            headerFont.setFontHeightInPoints((short) 16);
            headerFont.setFontName("Bahnschrift Light");
            headerFont.setBold(true);

            CellStyle headerStyle = wb.createCellStyle();
            headerStyle.cloneStyleFrom(dataCellStyle); // переносим выравнивание и рамки
            headerStyle.setFont(headerFont);

            Row header = sheet.createRow(0);
            header.setHeightInPoints(24); // шапка заметно выше данных
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 1;
            for (OzRecord r : records.values()) {
                Row row = sheet.createRow(rowNum);
                row.createCell(0).setCellValue(rowNum);
                row.createCell(1).setCellValue(r.getLastUpdatedFormatted());
                row.createCell(2).setCellValue(r.getName());
                row.createCell(3).setCellValue(r.getZel());
                row.createCell(4).setCellValue(r.getTipSnar());
                row.createCell(5).setCellValue(r.getRashodPodano());
                row.createCell(6).setCellValue(r.getRashodFact());
                for (int i = 0; i < headers.length; i++) {
                    row.getCell(i).setCellStyle(dataCellStyle);
                }
                rowNum++;
            }

            //выравниваем по ширине
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            try (FileOutputStream out = new FileOutputStream(FILE)) {
                wb.write(out);
            }
        } catch (IOException e) {
            Logger.getLogger(OzExcelStore.class.getName()).info(e.getMessage());
        }
    }

    private String cellString(Cell cell) {
        if (cell == null) return "";
        return cell.getCellType() == CellType.NUMERIC
                ? String.valueOf((int) cell.getNumericCellValue())
                : cell.getStringCellValue().trim();
    }
}

