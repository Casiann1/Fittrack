package com.fittrack.repository;

import com.fittrack.exception.InvalidMeasurementException;
import com.fittrack.exception.LogNotFoundException;
import com.fittrack.model.tracking.DailyLog;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryDailyLogRepository implements DailyLogRepository {

    private final Map<LocalDate, DailyLog> storage = new HashMap<>();

    @Override
    public void save(DailyLog entity) {
        if (entity == null) {
            throw new InvalidMeasurementException("DailyLog nu poate fi null.");
        }
        storage.put(entity.getDate(), entity);
    }

    @Override
    public Optional<DailyLog> findById(LocalDate date) {
        if (date == null) {
            throw new InvalidMeasurementException("Data nu poate fi null.");
        }
        return Optional.ofNullable(storage.get(date));
    }

    @Override
    public List<DailyLog> findAll() {
        List<DailyLog> logs = new ArrayList<>(storage.values());
        logs.sort(Comparator.comparing(DailyLog::getDate));
        return logs;
    }

    @Override
    public void deleteById(LocalDate date) {
        if (date == null) {
            throw new InvalidMeasurementException("Data nu poate fi null.");
        }
        if (storage.remove(date) == null) {
            throw new LogNotFoundException("Nu exista log pentru data: " + date);
        }
    }

    @Override
    public List<DailyLog> findBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new InvalidMeasurementException("Datele de inceput si sfarsit nu pot fi null.");
        }
        if (startDate.isAfter(endDate)) {
            throw new InvalidMeasurementException("Data de inceput nu poate fi dupa data de sfarsit.");
        }

        List<DailyLog> result = new ArrayList<>();
        for (DailyLog log : storage.values()) {
            LocalDate date = log.getDate();
            if (!date.isBefore(startDate) && !date.isAfter(endDate)) {
                result.add(log);
            }
        }
        result.sort(Comparator.comparing(DailyLog::getDate));
        return result;
    }
}
