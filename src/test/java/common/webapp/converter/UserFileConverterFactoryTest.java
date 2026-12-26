package common.webapp.converter;

import static org.junit.jupiter.api.Assertions.*;

import java.io.InputStream;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import common.entity.User;
import common.exception.FileException;

class UserFileConverterFactoryTest {

    @Test
    void testExcelConverter() throws Exception {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream input = classLoader.getResourceAsStream("common/webapp/controller/users.xlsx")) {
            MockMultipartFile mockMultipartFile = new MockMultipartFile("fileData", input);
            List<User> users = UserFileConverterFactory.createConverter(FileType.EXCEL).convert(mockMultipartFile);

            assertEquals(3, users.size());
            assertEquals("normaluser1", users.get(0).getUsername());
            assertEquals("normaluser1", users.get(0).getPassword());
            assertEquals("user1", users.get(0).getFirstName());
            assertNull(users.get(0).getLastName());
            assertEquals("user1@foo.bar", users.get(0).getEmail());
            assertEquals("t", users.get(2).getUsername());
            assertEquals("t", users.get(2).getLastName());
        }
    }

    @Test
    void testExcelConverterInvalidFile() throws Exception {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream input = classLoader.getResourceAsStream("common/webapp/controller/users.csv")) {
            MockMultipartFile mockMultipartFile = new MockMultipartFile("fileData", input);
            FileConverter<User> converter = UserFileConverterFactory.createConverter(FileType.EXCEL);

            assertThrows(FileException.class, () -> converter.convert(mockMultipartFile));
        }
    }
}
