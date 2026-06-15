package com.stackly.drbs.controller;

import com.stackly.drbs.service.FileBackupService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileBackupController {

    private final FileBackupService fileBackupService;

    @PostMapping("/backup")
    public ResponseEntity<String> backupFiles() {
        return ResponseEntity.ok(fileBackupService.backupFiles());
    }
}
