package com.stackly.drbs.serviceimpl;

import com.stackly.drbs.entity.RestoreLog;
import com.stackly.drbs.exception.ResourceNotFoundException;
import com.stackly.drbs.repository.RestoreLogRepository;
import com.stackly.drbs.service.RestoreService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RestoreServiceImpl implements RestoreService {

    private static final Logger logger =
            LoggerFactory.getLogger(RestoreServiceImpl.class);

    private final RestoreLogRepository restoreLogRepository;

    @Value("${file.storage.location}")
    private String uploadFolder;

    @Value("${file.backup.location}")
    private String backupFolder;

    @Override
    @Retryable(
            retryFor = Exception.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000)
    )
    public String restoreFiles(String backupFolderName) {

        logger.info("Restore Process Started");

        try {

            File backupDirectory = new File(
                    backupFolder +
                            File.separator +
                            backupFolderName
            );

            if (!backupDirectory.exists()) {
                throw new RuntimeException("Backup Folder Not Found");
            }

            File uploadDirectory = new File(uploadFolder);

            if (!uploadDirectory.exists()) {
                uploadDirectory.mkdirs();
            }

            File[] files = backupDirectory.listFiles();

            if (files == null || files.length == 0) {
                return "No Files Found In Backup Folder";
            }

            for (File file : files) {

                if (file.isFile()) {

                    logger.info(
                            "Restoring File : {}",
                            file.getName()
                    );

                    Files.copy(
                            file.toPath(),
                            new File(
                                    uploadDirectory,
                                    file.getName()
                            ).toPath(),
                            StandardCopyOption.REPLACE_EXISTING
                    );
                }
            }

            RestoreLog log = RestoreLog.builder()
                    .backupFolder(backupFolderName)
                    .status("SUCCESS")
                    .restoreTime(LocalDateTime.now())
                    .build();

            restoreLogRepository.save(log);

            logger.info("Restore Completed Successfully");

            return "Restore Completed Successfully";

        } catch (Exception e) {

            RestoreLog log = RestoreLog.builder()
                    .backupFolder(backupFolderName)
                    .status("FAILED")
                    .restoreTime(LocalDateTime.now())
                    .build();

            restoreLogRepository.save(log);

            logger.error("Restore Failed", e);

            throw new ResourceNotFoundException(e.getMessage());
        }
    }

    @Override
    public RestoreLog getRestoreStatus(Long id) {

        return restoreLogRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Restore Log Not Found"
                        ));
    }

    @Recover
    public String recover(Exception e) {

        logger.error(
                "Restore Failed After 3 Retry Attempts",
                e
        );

        return "Restore Failed After 3 Attempts : "
                + e.getMessage();
    }
}