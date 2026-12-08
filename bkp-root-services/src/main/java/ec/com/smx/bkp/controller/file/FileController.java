package ec.com.smx.bkp.controller.file;

import ec.com.kruger.spring.vo.v3.common.BaseResponseVo;
import ec.com.kruger.spring.ws.v3.controller.BaseController;
import ec.com.kruger.ss.v3.model.StorageObject;
import ec.com.smx.bkp.file.connector.IFileConnector;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * Class to controller service rest upload files.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/files")
@Lazy
@Tag(name = "File", description = "The files API")
public class FileController extends BaseController {

  @Lazy
  @Autowired
  private IFileConnector fileConnector;

  /**
   * Upload file by SFTP.
   *
   * @param file MultipartFile
   * @return FileVo
   * @throws IOException error
   * @author CWC on 05/11/2026.
   */
  @PostMapping(path = "")
  @Operation(summary = "Upload file by SFTP.")
  public ResponseEntity<BaseResponseVo<Object>> upload(@RequestParam("file") MultipartFile file)
      throws IOException {
    return ResponseEntity.ok(
        BaseResponseVo.builder().data(this.fileConnector.upload(file)).build());
  }

  /**
   * Download file by SFTP.
   *
   * @param keyId id file
   * @return byte[]
   * @throws IOException error
   * @author CWC on 05/11/2026.
   */
  @GetMapping
  @Operation(summary = "Download file by SFTP.")
  public ResponseEntity<byte[]> download(@RequestParam("keyId") String keyId)
      throws IOException {
    StorageObject storageObject = this.fileConnector.download(keyId);
    if (null == storageObject) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
        "attachment; filename=".concat(storageObject.getName())).body(storageObject.getBytes());
  }

  /**
   * Delete file name by SFTP
   *
   * @param fileName The file name
   * @return BaseResponseVo
   * @throws IOException error
   * @author components on 2024/07/12.
   */
  @PostMapping(path = "/delete")
  @Operation(summary = "Delete file name by SFTP.")
  public ResponseEntity<BaseResponseVo<Object>> delete(@RequestParam("fileName") String fileName) throws IOException {
    return ResponseEntity.ok(BaseResponseVo.builder().data(this.fileConnector.delete(fileName)).build());
  }

  /**
   * List files in remote directory by SFTP.
   *
   * @param remoteDirectory The remote directory path
   * @return List of file names
   * @author components
   */
  @GetMapping(path = "/list")
  @Operation(summary = "List files in directory by SFTP.")
  public ResponseEntity<BaseResponseVo<List<String>>> listFiles(@RequestParam("remoteDirectory") String remoteDirectory) {
    return ResponseEntity.ok(BaseResponseVo.<List<String>>builder().data(this.fileConnector.listFiles(remoteDirectory)).build());
  }
}
