package ec.com.smx.bkp.file.connector;

import ec.com.kruger.ss.v3.model.StorageObject;
import ec.com.smx.bkp.vo.file.FileVo;
import java.io.IOException;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

/**
 * File Connector specification.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
public interface IFileConnector {

  /**
   * Upload file by SFTP.
   *
   * @param file MultipartFile
   * @return FileVo
   */
  FileVo upload(MultipartFile file) throws IOException;

  /**
   * Download file by SFTP.
   *
   * @param keyId id
   * @return StorageObject
   */
  StorageObject download(String keyId) throws IOException;

  /**
   * Delete file name by SFTP.
   *
   * @param fileName The file name
   * @return boolean
   * @throws IOException error
   */
  boolean delete(String fileName) throws IOException;

  /**
   * List files in remote directory by SFTP.
   *
   * @param remoteDirectory The remote directory path
   * @return List of file names
   */
  List<String> listFiles(String remoteDirectory);
}
