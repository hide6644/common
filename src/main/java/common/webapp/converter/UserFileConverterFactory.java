package common.webapp.converter;

import java.io.IOException;
import java.io.InputStreamReader;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;

import org.apache.commons.io.FileUtils;
import org.apache.poi.EncryptedDocumentException;
import org.springframework.core.io.ClassPathResource;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.bean.ColumnPositionMappingStrategy;
import com.opencsv.bean.CsvToBean;

import common.Constants;
import common.entity.BaseObjects;
import common.entity.User;
import common.entity.Users;
import common.exception.FileException;
import common.webapp.converter.util.ExcelFileReader;
import common.webapp.converter.util.XmlFileReader;

/**
 * Userファイル変換処理クラスの関数を生成する.
 */
public class UserFileConverterFactory {

    /**
     * プライベート・コンストラクタ.
     */
    private UserFileConverterFactory() {
    }

    /**
     * ファイルタイプに合わせた、ファイル変換処理を生成する.
     *
     * @param fileType
     *            ファイルタイプ
     * @return ファイル変換処理クラスの関数
     */
    public static FileConverter<User> createConverter(FileType fileType) {
        return switch (fileType) {
        case XML -> createXmlConverter();
        case EXCEL -> createExcelConverter();
        case CSV -> createCsvConverter();
        case null, default -> throw new FileException("errors.fileType");
        };
    }

    /**
     * XMLファイル変換処理を生成する.
     *
     * @return XMLファイル変換処理クラスの関数
     */
    @SuppressWarnings("unchecked")
    private static FileConverter<User> createXmlConverter() {
        return multipartFile -> {
            try {
                return ((BaseObjects<User>) XmlFileReader.read(JAXBContext.newInstance(Users.class), multipartFile)).getObjects();
            } catch (IOException e) {
                throw new FileException("errors.io", e);
            } catch (JAXBException e) {
                throw new FileException("errors.convert", e);
            }
        };
    }

    /**
     * EXCELファイル変換処理を生成する.
     *
     * @return EXCELファイル変換処理クラスの関数
     */
    private static FileConverter<User> createExcelConverter() {
        return multipartFile -> {
            try {
                return ExcelFileReader.read(multipartFile, 1, 5, values -> {
                    var user = new User();
                    user.setUsername(values[0]);
                    user.setPassword(values[1]);
                    user.setFirstName(values[2]);
                    user.setLastName(values[3]);
                    user.setEmail(values[4]);
                    return user;
                });
            } catch (IOException e) {
                throw new FileException("errors.io", e);
            } catch (EncryptedDocumentException | IllegalArgumentException e) {
                throw new FileException("errors.convert", e);
            }
        };
    }

    /**
     * CSVファイル変換処理を生成する.
     *
     * @return CSVファイル変換処理クラスの関数
     */
    private static FileConverter<User> createCsvConverter() {
        return multipartFile -> {
            try (var is = new InputStreamReader(multipartFile.getInputStream(), Constants.ENCODING);
                    CSVReader reader = new CSVReaderBuilder(is).withSkipLines(1).build()) {
                ColumnPositionMappingStrategy<User> strat = new ColumnPositionMappingStrategy<>();
                strat.setType(User.class);
                strat.setColumnMapping(FileUtils.readFileToString(new ClassPathResource("/common/webapp/converter/User.csv").getFile(), Constants.ENCODING).split(","));

                CsvToBean<User> csv = new CsvToBean<>();
                csv.setCsvReader(reader);
                csv.setMappingStrategy(strat);
                return csv.parse();
            } catch (IOException e) {
                throw new FileException("errors.io", e);
            } catch (IllegalStateException e) {
                throw new FileException("errors.convert", e);
            }
        };
    }
}
