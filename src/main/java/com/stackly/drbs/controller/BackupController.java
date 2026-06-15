package com.stackly.drbs.controller;

import com.stackly.drbs.entity.BackupMetaData;
import com.stackly.drbs.repository.BackupMetadataRepository;
import com.stackly.drbs.service.BackupService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/backup")
@RequiredArgsConstructor
public class BackupController {
    private final BackupService backupService;
    private final BackupMetadataRepository repository;

    @PostMapping("/start")
    public ResponseEntity<?> startBackup() {
        return ResponseEntity.ok(
        backupService.startBackup());
    }

    @GetMapping("/status/{id}")
    public ResponseEntity<BackupMetaData> getStatus(@PathVariable Long id) {
        return ResponseEntity.ok(
                backupService.getBackupStatus(id)
        );
    }

    @GetMapping("/history")
    public List<BackupMetaData> getHistory() {
        return repository.findAll();
    }

}
