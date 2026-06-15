package com.stackly.drbs.serviceimpl;


import com.stackly.drbs.entity.BackupMetaData;
import com.stackly.drbs.exception.ResourceNotFoundException;
import com.stackly.drbs.repository.BackupMetadataRepository;
import com.stackly.drbs.service.BackupService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BackupServiceImpl implements BackupService {
    private final BackupMetadataRepository repository;

    @Value("${backup.location}")
    private String backupLocation;

    @Override
    public BackupMetaData startBackup() {

        File folder = new File(backupLocation);

        String fileName =
                "db_backup_" +
                        System.currentTimeMillis() +
                        ".sql";

        try {

            if (!folder.exists()) {
                folder.mkdirs();
            }

            File backupFile = new File(folder, fileName);

            FileWriter writer = new FileWriter(backupFile);
            writer.write("-- Database Backup File");
            writer.close();

            BackupMetaData metadata =
                    BackupMetaData.builder()
                            .fileName(fileName)
                            .checksum("DB_BACKUP")
                            .backupFolder(folder.getAbsolutePath())
                            .status("SUCCESS")
                            .backupTime(LocalDateTime.now())
                            .build();

            return repository.save(metadata);

        } catch (Exception e) {

            BackupMetaData metadata =
                    BackupMetaData.builder()
                            .fileName(fileName)
                            .checksum("FAILED")
                            .backupFolder(folder.getAbsolutePath())
                            .status("FAILED")
                            .backupTime(LocalDateTime.now())
                            .build();

            return repository.save(metadata);
        }
    }
    @Override
    public BackupMetaData getBackupStatus(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Backup Not Found"));
    }
}
