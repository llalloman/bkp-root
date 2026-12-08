package ec.com.smx.bkp.file.connector;

import ec.com.kruger.ss.v3.integration.RemoteStorageService;
import ec.com.kruger.ss.v3.model.StorageObject;
import ec.com.smx.bkp.common.BkpRootConstants;
import ec.com.smx.bkp.vo.file.FileVo;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * File connector implementation.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@Lazy
@Component
public class FileConnector implements IFileConnector {

  private static final String SEPARATOR = "/";

  private final RemoteStorageService remoteStorageService;

  /**
   * Constructor for FileConnector.
   *
   * @param remoteStorageService The remote storage service
   */
  @Autowired
  public FileConnector(RemoteStorageService remoteStorageService) {
    this.remoteStorageService = remoteStorageService;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public FileVo upload(MultipartFile file) throws IOException {
    String originalFilename = file.getOriginalFilename();
    String dateGrouper = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    String generatedIdentifier = "SID_" + UUID.randomUUID().toString();

    String storageKeyIdentifier = BkpRootConstants.CONTEXT + SEPARATOR +
        BkpRootConstants.FOLDER + SEPARATOR +
        dateGrouper + SEPARATOR +
        generatedIdentifier;

    String fullRemotePath = storageKeyIdentifier + SEPARATOR + originalFilename;

    try (InputStream inputStream = file.getInputStream()) {
      this.remoteStorageService.uploadFile(fullRemotePath, inputStream);
    } catch (Exception exception) {
      throw new IOException("Error al subir archivo SFTP en ruta: " + fullRemotePath, exception);
    }

    return FileVo.builder()
        .fileName(originalFilename)
        .contentType(file.getContentType())
        .keyId(storageKeyIdentifier)
        .build();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public StorageObject download(String keyId) throws IOException {
    if (StringUtils.isBlank(keyId)) {
      return null;
    }

    String remoteFilePath = keyId;
    String fileName;

    try {
      List<String> files = this.remoteStorageService.listFiles(keyId);
      List<String> validFiles;
      if (files == null) {
        validFiles = List.of();
      } else {
        validFiles = files.stream()
            .filter(fileItem -> !".".equals(fileItem) && !"..".equals(fileItem))
            .toList();
      }

      if (validFiles.isEmpty()) {
        fileName = keyId.substring(keyId.lastIndexOf('/') + 1);
      } else {
        fileName = validFiles.get(0);
        remoteFilePath = keyId.endsWith(SEPARATOR) ? keyId + fileName : keyId + SEPARATOR + fileName;
      }

      try (InputStream inputStream = this.remoteStorageService.downloadFile(remoteFilePath)) {
        if (inputStream == null) {
          return null;
        }
        byte[] fileBytes = inputStream.readAllBytes();
        StorageObject storageObject = new StorageObject(keyId, fileName, remoteFilePath, keyId);
        storageObject.setBytes(fileBytes);
        return storageObject;
      }
    } catch (Exception exception) {
      throw new IOException("Error al descargar archivo SFTP para keyId: " + keyId, exception);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean delete(String fileName) throws IOException {
    if (StringUtils.isBlank(fileName)) {
      return false;
    }

    String sanitizedFileName = fileName.replace("\"", "").trim();
    if (StringUtils.isBlank(sanitizedFileName)) {
      return false;
    }

    String remotePath;
    if (sanitizedFileName.contains("/")) {
      remotePath = sanitizedFileName;
    } else {
      remotePath = BkpRootConstants.CONTEXT + SEPARATOR +
          BkpRootConstants.FOLDER + SEPARATOR + "GROUPER" + SEPARATOR +
          sanitizedFileName;
    }

    try {
      return this.remoteStorageService.deleteFile(remotePath);
    } catch (Exception exception) {
      throw new IOException("Error al eliminar archivo SFTP en ruta: " + remotePath, exception);
    }
  }

  /**
   * Elimina un conjunto de archivos en lote mediante concurrencia administrada.
   *
   * @param remotePaths Lista de rutas remotas a eliminar
   */
  public void deleteFilesBatch(List<String> remotePaths) {
    if (remotePaths == null || remotePaths.isEmpty()) {
      return;
    }
    this.remoteStorageService.deleteFilesBatch(remotePaths);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<String> listFiles(String remoteDirectory) {
    if (StringUtils.isBlank(remoteDirectory)) {
      return List.of();
    }
    return this.remoteStorageService.listFiles(remoteDirectory);
  }
}
