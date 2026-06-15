package com.stackly.drbs.service;

import com.stackly.drbs.entity.BackupMetaData;

public interface BackupService {
    BackupMetaData startBackup();
    BackupMetaData getBackupStatus(Long id);
}
