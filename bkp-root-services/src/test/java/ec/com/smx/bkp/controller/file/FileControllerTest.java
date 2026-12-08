package ec.com.smx.bkp.controller.file;

import ec.com.kruger.spring.ws.v3.controller.test.MockMvcControllerBaseTest;
import ec.com.kruger.ss.v3.model.StorageObject;
import ec.com.smx.bkp.file.connector.FileConnector;
import ec.com.smx.bkp.vo.file.FileVo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.restdocs.RestDocumentationContextProvider;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test class for FileController.
 *
 * @author CWC on 05/11/2026.
 */
@ExtendWith({MockitoExtension.class, SpringExtension.class})
class FileControllerTest extends MockMvcControllerBaseTest {

  @InjectMocks
  private FileController controller;

  @Mock
  private FileConnector fileConnector;

  @BeforeEach
  void setup(RestDocumentationContextProvider provider) {
    try {
      super.setUpBase(controller, provider);
    } catch (Exception e) {
      throw new IllegalStateException("Setup failed", e);
    }
  }

  @Test
  void uploadTest() throws Exception {

    MockMultipartFile file = new MockMultipartFile("file", "hello.txt", MediaType.TEXT_PLAIN_VALUE,
        "Hello, World!".getBytes());
    when(fileConnector.upload(file)).thenReturn(new FileVo());
    mockMvc.perform(multipart("/api/v1/files").file(file)).andExpect(status().isOk());
    org.junit.jupiter.api.Assertions.assertNotNull(mockMvc, "MockMvc should be initialized");
  }

  @Test
  void downloadTest() throws Exception {
    StorageObject storageObject = new StorageObject("file.txt");
    storageObject.setBytes("Hello, World!".getBytes());
    when(fileConnector.download("1234")).thenReturn(storageObject);
    mockMvc.perform(
            get("/baseServices/api/v1/files").param("keyId", "1234").contextPath("/baseServices")
                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
        .andDo(MockMvcResultHandlers.print());
    org.junit.jupiter.api.Assertions.assertNotNull(mockMvc, "MockMvc should be initialized");
  }

  @Test
  void downloadTestFail() throws Exception {
    when(fileConnector.download("1234")).thenReturn(null);
    mockMvc.perform(
            get("/baseServices/api/v1/files").param("keyId", "1234").contextPath("/baseServices")
                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isNotFound())
        .andDo(MockMvcResultHandlers.print());
    org.junit.jupiter.api.Assertions.assertNotNull(mockMvc, "MockMvc should be initialized");
  }

  @Test
  void deleteTest() throws Exception {
    when(fileConnector.delete("file.txt")).thenReturn(true);
    mockMvc.perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/v1/files/delete").param("fileName", "file.txt")
                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
        .andDo(MockMvcResultHandlers.print());
    org.junit.jupiter.api.Assertions.assertNotNull(mockMvc, "MockMvc should be initialized");
  }

  @Test
  void listFilesTest() throws Exception {
    when(fileConnector.listFiles("dir")).thenReturn(java.util.List.of("file1.txt"));
    mockMvc.perform(
            get("/api/v1/files/list").param("remoteDirectory", "dir")
                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
        .andDo(MockMvcResultHandlers.print());
    org.junit.jupiter.api.Assertions.assertNotNull(mockMvc, "MockMvc should be initialized");
  }
}
