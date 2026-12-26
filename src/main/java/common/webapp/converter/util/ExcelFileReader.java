package common.webapp.converter.util;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.web.multipart.MultipartFile;

/**
 * エクセルファイルを解析するクラス.
 */
public class ExcelFileReader {

    /**
     * プライベート・コンストラクタ.
     * Utilityクラスはインスタンス化禁止.
     */
    private ExcelFileReader() {
    }

    /**
     * Excelファイルから値を抽出し、行ごとに変換する.
     *
     * @param <T>
     *            変換後の要素型
     * @param excelFile
     *            エクセルファイル
     * @param startRow
     *            読み込み開始行インデックス(0始まり)
     * @param columnCount
     *            読み込む列数
     * @param rowMapper
     *            行データを要素へ変換する関数
     * @return 抽出した要素リスト
     * @throws IOException
     *             {@link IOException}
     */
    public static <T> List<T> read(MultipartFile excelFile, int startRow, int columnCount, Function<String[], T> rowMapper) throws IOException {
        List<T> results = new ArrayList<>();

        try (var excelInputStream = excelFile.getInputStream();
                Workbook workbook = WorkbookFactory.create(excelInputStream)) {
            if (workbook.getNumberOfSheets() == 0) {
                return results;
            }

            Sheet sheet = workbook.getSheetAt(0);
            var formatter = new DataFormatter();

            for (int rowIndex = startRow; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) {
                    break;
                }

                String[] values = new String[columnCount];
                boolean allBlank = true;

                for (int colIndex = 0; colIndex < columnCount; colIndex++) {
                    var cell = row.getCell(colIndex);
                    String text = cell != null ? formatter.formatCellValue(cell) : "";
                    if (!text.isEmpty()) {
                        values[colIndex] = text;
                        allBlank = false;
                    }
                }

                if (allBlank) {
                    break;
                }

                results.add(rowMapper.apply(values));
            }
        }

        return results;
    }
}
