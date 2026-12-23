package com.fittrack.repository;

import com.fittrack.model.tracking.DailyLog;

import java.time.LocalDate;
import java.util.List;

public interface DailyLogRepository extends Repository<DailyLog, LocalDate> {
    List<DailyLog> findBetween(LocalDate startDate, LocalDate endDate);
}
