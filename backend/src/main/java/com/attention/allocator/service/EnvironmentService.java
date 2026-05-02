package com.attention.allocator.service;

import com.attention.allocator.dto.EnvironmentDTO;
import com.attention.allocator.entity.DailyEnvironment;
import com.attention.allocator.enums.WorkloadLevel;
import com.attention.allocator.repository.EnvironmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class EnvironmentService {

    private final EnvironmentRepository environmentRepository;
    private final Random random = new Random();

    public EnvironmentDTO getTodayEnvironment() {
        LocalDate today = LocalDate.now();
        return getEnvironmentByDate(today);
    }

    public EnvironmentDTO getEnvironmentByDate(LocalDate date) {
        Optional<DailyEnvironment> existing = environmentRepository.findByDate(date);
        if (existing.isPresent()) {
            return EnvironmentDTO.fromEntity(existing.get());
        }
        DailyEnvironment created = createRandomEnvironment(date);
        return EnvironmentDTO.fromEntity(created);
    }

    public Optional<DailyEnvironment> getEnvironmentEntityByDate(LocalDate date) {
        return environmentRepository.findByDate(date);
    }

    public List<EnvironmentDTO> getEnvironmentsBetween(LocalDate startDate, LocalDate endDate) {
        return environmentRepository.findByDateBetweenOrderByDateAsc(startDate, endDate).stream()
                .map(EnvironmentDTO::fromEntity)
                .toList();
    }

    @Transactional
    public DailyEnvironment createRandomEnvironment(LocalDate date) {
        if (environmentRepository.existsByDate(date)) {
            return environmentRepository.findByDate(date).orElseThrow();
        }
        
        WorkloadLevel[] workloads = WorkloadLevel.values();
        int workloadIndex = random.nextInt(workloads.length);
        WorkloadLevel workload = workloads[workloadIndex];
        
        double moodBase = (random.nextDouble() * 2.0) - 1.0;
        double interruption = random.nextDouble();
        double sleepQuality = 0.4 + random.nextDouble() * 0.6;
        
        DailyEnvironment env = DailyEnvironment.builder()
                .date(date)
                .workload(workload)
                .moodBase(moodBase)
                .interruption(interruption)
                .sleepQuality(sleepQuality)
                .build();
        
        return environmentRepository.save(env);
    }

    @Transactional
    public EnvironmentDTO createOrUpdateEnvironment(EnvironmentDTO.CreateEnvironmentDTO dto) {
        LocalDate date = dto.getDate() != null ? dto.getDate() : LocalDate.now();
        
        if (Boolean.TRUE.equals(dto.getRandom())) {
            return EnvironmentDTO.fromEntity(createRandomEnvironment(date));
        }
        
        DailyEnvironment env = environmentRepository.findByDate(date)
                .orElseGet(() -> DailyEnvironment.builder().date(date).build());
        
        if (dto.getWorkload() != null) {
            env.setWorkload(dto.getWorkload());
        }
        if (dto.getMoodBase() != null) {
            env.setMoodBase(dto.getMoodBase());
        }
        if (dto.getInterruption() != null) {
            env.setInterruption(dto.getInterruption());
        }
        if (dto.getSleepQuality() != null) {
            env.setSleepQuality(dto.getSleepQuality());
        }
        
        DailyEnvironment saved = environmentRepository.save(env);
        return EnvironmentDTO.fromEntity(saved);
    }

    @Transactional
    public void generateWeeklyEnvironments() {
        LocalDate today = LocalDate.now();
        for (int i = 0; i < 7; i++) {
            LocalDate date = today.plusDays(i);
            if (!environmentRepository.existsByDate(date)) {
                createRandomEnvironment(date);
            }
        }
    }

    public double calculateEnergyConsumptionMultiplier(LocalDate date) {
        return environmentRepository.findByDate(date)
                .map(env -> env.getWorkload().getEnergyConsumptionMultiplier())
                .orElse(1.0);
    }

    public double calculateFocusReduction(LocalDate date) {
        return environmentRepository.findByDate(date)
                .map(DailyEnvironment::getFocusReductionFromInterruption)
                .orElse(0.0);
    }

    public double calculateRecoveryMultiplier(LocalDate date) {
        return environmentRepository.findByDate(date)
                .map(DailyEnvironment::getRecoveryMultiplierFromSleep)
                .orElse(0.75);
    }

    public double calculateHappinessModifier(LocalDate date) {
        return environmentRepository.findByDate(date)
                .map(DailyEnvironment::getHappinessModifier)
                .orElse(0.0);
    }

    public double calculateBurnoutMultiplier(LocalDate date) {
        return environmentRepository.findByDate(date)
                .map(env -> env.getWorkload().getBurnoutIncreaseMultiplier())
                .orElse(1.0);
    }
}
