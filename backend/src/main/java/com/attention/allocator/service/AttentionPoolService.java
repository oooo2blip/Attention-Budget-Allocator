package com.attention.allocator.service;

import com.attention.allocator.dto.AttentionPoolConfigDTO;
import com.attention.allocator.entity.AttentionPool;
import com.attention.allocator.repository.AttentionPoolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AttentionPoolService {

    private final AttentionPoolRepository attentionPoolRepository;

    private static final int DEFAULT_TOTAL_ATTENTION = 100;
    private static final boolean DEFAULT_ALLOW_OVERDRAFT = false;

    public AttentionPool getOrCreatePoolForToday() {
        return getOrCreatePoolForDate(LocalDate.now());
    }

    public AttentionPool getOrCreatePoolForDate(LocalDate date) {
        Optional<AttentionPool> existingPool = attentionPoolRepository.findByDate(date);
        return existingPool.orElseGet(() -> createDefaultPool(date));
    }

    private AttentionPool createDefaultPool(LocalDate date) {
        AttentionPool pool = new AttentionPool();
        pool.setDate(date);
        pool.setTotalAttention(DEFAULT_TOTAL_ATTENTION);
        pool.setAllowOverdraft(DEFAULT_ALLOW_OVERDRAFT);
        return attentionPoolRepository.save(pool);
    }

    @Transactional
    public AttentionPool updatePoolConfig(AttentionPoolConfigDTO config) {
        return updatePoolConfigForDate(LocalDate.now(), config);
    }

    @Transactional
    public AttentionPool updatePoolConfigForDate(LocalDate date, AttentionPoolConfigDTO config) {
        AttentionPool pool = getOrCreatePoolForDate(date);
        pool.setTotalAttention(config.getTotalAttention());
        pool.setAllowOverdraft(config.getAllowOverdraft());
        return attentionPoolRepository.save(pool);
    }

    public AttentionPool getPoolByDate(LocalDate date) {
        return attentionPoolRepository.findByDate(date).orElse(null);
    }

    public AttentionPool getPoolForToday() {
        return getPoolByDate(LocalDate.now());
    }
}
