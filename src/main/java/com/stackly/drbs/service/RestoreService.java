package com.stackly.drbs.service;

import com.stackly.drbs.entity.RestoreLog;

public interface RestoreService {
    String restoreFiles(String backupFolderName);

    RestoreLog getRestoreStatus(Long id);
}
