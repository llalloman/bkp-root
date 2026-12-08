package ec.com.smx.bkp.file.connector;

import ec.com.kruger.ss.v3.integration.RemoteStorageService;
import ec.com.kruger.ss.v3.model.StorageObject;
import ec.com.smx.bkp.vo.file.FileVo;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * File connector test.
 *
 * @author CWC on 05/11/2026.
 */
@ExtendWith(MockitoExtension.class)
class FileConnectorTest {

  @InjectMocks
  private FileConnector fileConnector;

  @Mock
  private RemoteStorageService remoteStorageService;

  @Test
  void uploadTest() throws Exception {
    String filename = "sampleFile.txt";
    MultipartFile file = new MockMultipartFile(
        "uploaded-file",
        filename,
        "text/plain",
        "This is the file content".getBytes()
    );

    when(remoteStorageService.uploadFile(anyString(), any(InputStream.class))).thenReturn(true);

    FileVo fileVo = fileConnector.upload(file);

    Assertions.assertNotNull(fileVo.getKeyId(), "Key ID should not be null");
  }

  @Test
  void downloadTest() throws Exception {
    String sampleContent = "This is the file content";
    when(remoteStorageService.listFiles(anyString())).thenReturn(List.of("sampleFile.txt"));
    when(remoteStorageService.downloadFile(anyString()))
        .thenReturn(new ByteArrayInputStream(sampleContent.getBytes()));

    StorageObject storageObject = fileConnector.download("baseapp/DOCUMENTOS/2026-09-30/SID_123");

    Assertions.assertEquals("sampleFile.txt", storageObject.getName(), "Name should match");
  }

  @Test
  void downloadDirectFilePathTest() throws Exception {
    String sampleContent = "Direct content";
    when(remoteStorageService.listFiles("baseapp/DOCUMENTOS/file.txt")).thenReturn(List.of());
    when(remoteStorageService.downloadFile("baseapp/DOCUMENTOS/file.txt"))
        .thenReturn(new ByteArrayInputStream(sampleContent.getBytes()));

    StorageObject storageObject = fileConnector.download("baseapp/DOCUMENTOS/file.txt");

    Assertions.assertEquals("file.txt", storageObject.getName(), "Name should match");
  }

  @Test
  void downloadNullKeyIdTest() throws Exception {
    StorageObject storageObject = fileConnector.download(null);
    Assertions.assertNull(storageObject, "Storage object should be null when keyId is null");
  }

  @Test
  void deleteTest() throws Exception {
    when(remoteStorageService.deleteFile(anyString())).thenReturn(true);

    boolean result = fileConnector.delete("Capture.JPG");

    Assertions.assertTrue(result, "Result should be true for successful deletion");
  }

  @Test
  void deleteBlankFilenameTest() throws Exception {
    boolean result = fileConnector.delete("");
    Assertions.assertFalse(result, "Deletion of blank filename should return false");
  }

  @Test
  void uploadExceptionTest() throws Exception {
    MultipartFile file = new MockMultipartFile("file", "test.txt", "text/plain", "content".getBytes());
    doThrow(new RuntimeException("Upload failed")).when(remoteStorageService).uploadFile(anyString(), any(InputStream.class));
    Assertions.assertThrows(Exception.class, () -> fileConnector.upload(file), "Should throw exception on upload failure");
  }

  @Test
  void downloadExceptionTest() {
    when(remoteStorageService.listFiles(anyString())).thenThrow(new RuntimeException("List failed"));
    Assertions.assertThrows(Exception.class, () -> fileConnector.download("test_id"), "Should throw exception on list failure");
  }

  @Test
  void downloadValidFilesEmptyTest() throws Exception {
    when(remoteStorageService.listFiles(anyString())).thenReturn(List.of(".", ".."));
    when(remoteStorageService.downloadFile(anyString())).thenReturn(new ByteArrayInputStream("content".getBytes()));
    StorageObject storageObject = fileConnector.download("path/to/test.txt");
    Assertions.assertEquals("test.txt", storageObject.getName(), "Name should match");
  }

  @Test
  void downloadStreamNullTest() throws Exception {
    when(remoteStorageService.listFiles(anyString())).thenReturn(List.of("file.txt"));
    when(remoteStorageService.downloadFile(anyString())).thenReturn(null);
    StorageObject storageObject = fileConnector.download("path/to/test");
    Assertions.assertNull(storageObject, "Storage object should be null when download stream is null");
  }

  @Test
  void deleteExceptionTest() {
    doThrow(new RuntimeException("Delete failed")).when(remoteStorageService).deleteFile(anyString());
    Assertions.assertThrows(Exception.class, () -> fileConnector.delete("test.txt"), "Should throw exception on delete failure");
  }

  @Test
  void deleteFilesBatchTest() {
    List<String> paths = List.of("path1", "path2");
    fileConnector.deleteFilesBatch(paths);
    verify(remoteStorageService).deleteFilesBatch(paths);
  }

  @Test
  void deleteFilesBatchNullOrEmptyTest() {
    fileConnector.deleteFilesBatch(null);
    fileConnector.deleteFilesBatch(Collections.emptyList());
    verify(remoteStorageService, org.mockito.Mockito.never()).deleteFilesBatch(any());
  }

  @Test
  void listFilesTest() {
    List<String> expectedList = List.of("file1", "file2");
    when(remoteStorageService.listFiles("dir")).thenReturn(expectedList);
    List<String> result = fileConnector.listFiles("dir");
    Assertions.assertEquals(expectedList, result, "List should match expected list");
  }

  @Test
  void listFilesBlankTest() {
    List<String> result = fileConnector.listFiles("");
    Assertions.assertTrue(result.isEmpty(), "List should be empty for blank input");
  }
}
