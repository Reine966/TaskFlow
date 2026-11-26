package taskflow.export;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import taskflow.model.Task;

/**
 * Exporte les tâches dans un classeur Excel (.xlsx) avec Apache POI.
 *
 * La feuille contient une ligne d'en-tête, puis une ligne par tâche :
 * identifiant, titre, priorité, échéance (cellule vide si aucune) et statut.
 */
public class ExcelExporter {

    /** Nom du fichier utilisé quand l'utilisateur n'en saisit aucun. */
    public static final String DEFAULT_FILE_NAME = "taskflow-export.xlsx";

    private static final String SHEET_NAME = "Tâches";
    private static final String[] HEADERS = {"ID", "Titre", "Priorité", "Échéance", "Statut"};
    private static final String DATE_FORMAT = "yyyy-mm-dd";

    private static final int ID_COLUMN = 0;
    private static final int TITLE_COLUMN = 1;
    private static final int PRIORITY_COLUMN = 2;
    private static final int DUE_DATE_COLUMN = 3;
    private static final int STATUS_COLUMN = 4;

    // Largeurs des colonnes, en 1/256 de caractère (unité d'Excel)
    private static final int[] COLUMN_WIDTHS = {6 * 256, 40 * 256, 10 * 256, 12 * 256, 10 * 256};

    /**
     * Écrit d'abord un fichier temporaire, puis remplace le fichier demandé :
     * un échec en cours d'écriture ne laisse donc jamais un classeur à moitié écrit.
     *
     * @throws IOException si l'écriture est impossible (dossier inexistant, fichier ouvert dans Excel…)
     */
    public void export(List<Task> tasks, Path file) throws IOException {
        Path temporaryFile = file.resolveSibling(file.getFileName() + ".tmp");
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(SHEET_NAME);
            writeHeader(sheet);

            CellStyle dateStyle = workbook.createCellStyle();
            dateStyle.setDataFormat(workbook.getCreationHelper().createDataFormat().getFormat(DATE_FORMAT));

            int rowIndex = 1;
            for (Task task : tasks) {
                writeTask(sheet.createRow(rowIndex), task, dateStyle);
                rowIndex++;
            }

            for (int column = 0; column < COLUMN_WIDTHS.length; column++) {
                sheet.setColumnWidth(column, COLUMN_WIDTHS[column]);
            }

            try (OutputStream out = Files.newOutputStream(temporaryFile)) {
                workbook.write(out);
            }
            Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private void writeHeader(Sheet sheet) {
        Row header = sheet.createRow(0);
        for (int column = 0; column < HEADERS.length; column++) {
            header.createCell(column).setCellValue(HEADERS[column]);
        }
    }

    private void writeTask(Row row, Task task, CellStyle dateStyle) {
        row.createCell(ID_COLUMN).setCellValue(task.getId());
        row.createCell(TITLE_COLUMN).setCellValue(task.getTitle());
        row.createCell(PRIORITY_COLUMN).setCellValue(task.getPriority().getLabel());
        // Sans échéance, aucune cellule n'est créée : elle reste vide dans Excel
        if (task.getDueDate() != null) {
            Cell dueDate = row.createCell(DUE_DATE_COLUMN);
            dueDate.setCellValue(task.getDueDate());
            dueDate.setCellStyle(dateStyle);
        }
        row.createCell(STATUS_COLUMN).setCellValue(task.getStatus().getLabel());
    }
}
