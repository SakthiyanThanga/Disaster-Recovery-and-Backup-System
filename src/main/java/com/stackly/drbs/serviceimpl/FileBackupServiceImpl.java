package com.stackly.drbs.serviceimpl;

import com.stackly.drbs.entity.BackupMetaData;
import com.stackly.drbs.repository.BackupMetadataRepository;
import com.stackly.drbs.service.FileBackupService;
import com.stackly.drbs.util.ChecksumUtil;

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
public class FileBackupServiceImpl implements FileBackupService {

    private static final Logger logger =
            LoggerFactory.getLogger(FileBackupServiceImpl.class);

    @Value("${file.storage.location}")
    private String sourceFolder;

    @Value("${file.backup.location}")
    private String backupFolder;

    private final BackupMetadataRepository backupMetadataRepository;

    @Override
    @Retryable(
            retryFor = Exception.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000)
    )
    public String backupFiles() {

        logger.info("Backup Process Started");

        try {

            File source = new File(sourceFolder);

            if (!source.exists() || !source.isDirectory()) {
                throw new RuntimeException("Source Folder Not Found");
            }

            File destination = new File(
                    backupFolder + File.separator +
                            "backup_" + System.currentTimeMillis()
            );

            destination.mkdirs();

            File[] files = source.listFiles();

            if (files == null || files.length == 0) {
                return "No Files Found In Upload Folder";
            }

            for (File file : files) {

                if (file.isFile()) {

                    logger.info("Backing Up File : {}", file.getName());

                    File target =
                            new File(destination, file.getName());

                    Files.copy(
                            file.toPath(),
                            target.toPath(),
                            StandardCopyOption.REPLACE_EXISTING
                    );

                    String checksum =
                            ChecksumUtil.generateChecksum(target);

                    BackupMetaData metadata =
                            BackupMetaData.builder()
                                    .fileName(file.getName())
                                    .checksum(checksum)
                                    .backupFolder(destination.getName())
                                    .backupTime(LocalDateTime.now())
                                    .build();

                    backupMetadataRepository.save(metadata);

                    logger.info(
                            "Backup Metadata Saved For : {}",
                            file.getName()
                    );
                }
            }

            logger.info("Backup Completed Successfully");

            return "Backup Completed Successfully";

        } catch (Exception e) {

            logger.error("Backup Failed", e);

            throw new RuntimeException(e.getMessage());
        }
    }

    @Recover
    public String recover(Exception e) {

        logger.error(
                "Backup Failed After 3 Retry Attempts",
                e
        );

        return "Backup Failed After 3 Attempts : "
                + e.getMessage();
    }
}