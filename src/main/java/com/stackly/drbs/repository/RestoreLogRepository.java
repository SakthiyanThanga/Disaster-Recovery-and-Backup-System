package com.stackly.drbs.repository;

import com.stackly.drbs.entity.RestoreLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RestoreLogRepository
        extends JpaRepository<RestoreLog, Long> {
}
