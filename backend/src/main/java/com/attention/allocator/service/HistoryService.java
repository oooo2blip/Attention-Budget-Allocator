package com.attention.allocator.service;

import com.attention.allocator.entity.DailyResult;
import com.attention.allocator.repository.DailyResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class HistoryService {

    private final DailyResultRepository dailyResultRepository;

    public List<DailyResult> getAllHistory() {
        return dailyResultRepository.findAllByOrderByDateDesc();
    }

    public List<DailyResult> getHistoryByDateRange(LocalDate startDate, LocalDate endDate) {
        return dailyResultRepository.findByDateBetweenOrderByDateAsc(startDate, endDate);
    }

    public Optional<DailyResult> getDailyResultByDate(LocalDate date) {
        return dailyResultRepository.findByDate(date);
    }

    public List<DailyResult> getRecentHistory(int days) {
        LocalDate endDate = LocalDate.now();
        return dailyResultRepository.findRecentResults(endDate, days);
    }

    public void deleteHistoryByDate(LocalDate date) {
        dailyResultRepository.findByDate(date).ifPresent(dailyResultRepository::delete);
    }
}
