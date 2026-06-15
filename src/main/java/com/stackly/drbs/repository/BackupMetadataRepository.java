package com.stackly.drbs.repository;

import com.stackly.drbs.entity.BackupMetaData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BackupMetadataRepository
        extends JpaRepository<BackupMetaData, Long> {
}
