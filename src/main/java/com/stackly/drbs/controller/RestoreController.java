package com.stackly.drbs.controller;

import com.stackly.drbs.entity.RestoreLog;
import com.stackly.drbs.repository.RestoreLogRepository;
import com.stackly.drbs.service.RestoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/restore")
@RequiredArgsConstructor
public class    RestoreController {
    private final RestoreService restoreService;
    private final RestoreLogRepository restoreLogRepository;


    @PostMapping("/{backupFolder}")
    public ResponseEntity<String> restoreFiles(
            @PathVariable String backupFolder) {
        return ResponseEntity.ok(restoreService.restoreFiles(backupFolder));
    }

    @GetMapping("/status/{id}")
    public ResponseEntity<RestoreLog> getStatus(@PathVariable Long id) {
        return ResponseEntity.ok(restoreService.getRestoreStatus(id));
    }

    @GetMapping("/history")
    public List<RestoreLog> getHistory() {
        return restoreLogRepository.findAll();
    }
}
