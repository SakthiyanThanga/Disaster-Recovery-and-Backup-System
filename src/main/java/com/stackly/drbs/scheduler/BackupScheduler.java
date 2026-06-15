package com.stackly.drbs.scheduler;

import com.stackly.drbs.service.BackupService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class BackupScheduler {

    private final BackupService backupService;

    @Scheduled(cron = "0 0 0 * * ?")
    public void performBackup() {

        System.out.println("Scheduled Backup Started...");

        backupService.startBackup();

        System.out.println("Scheduled Backup Completed...");
    }
}
