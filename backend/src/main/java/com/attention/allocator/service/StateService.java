package com.attention.allocator.service;

import com.attention.allocator.dto.StateTrendDTO;
import com.attention.allocator.dto.UserStateDTO;
import com.attention.allocator.entity.StateHistory;
import com.attention.allocator.entity.UserState;
import com.attention.allocator.repository.StateHistoryRepository;
import com.attention.allocator.repository.UserStateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StateService {

    private final UserStateRepository userStateRepository;
    private final StateHistoryRepository stateHistoryRepository;

    private static final double INERTIA_FACTOR = 0.7;
    private static final double CHANGE_FACTOR = 0.3;

    public UserStateDTO getCurrentState() {
        LocalDate today = LocalDate.now();
        return getOrCreateStateForDate(today);
    }

    public UserStateDTO getStateByDate(LocalDate date) {
        return getOrCreateStateForDate(date);
    }

    public List<StateTrendDTO> getStateTrends(int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);
        
        List<StateHistory> historyList = stateHistoryRepository.findByDateBetweenOrderByDateAsc(startDate, endDate);
        List<StateTrendDTO> trends = new ArrayList<>();
        
        for (StateHistory history : historyList) {
            trends.add(StateTrendDTO.builder()
                    .date(history.getDate())
                    .energy(history.getEnergy())
                    .focus(history.getFocus())
                    .burnout(history.getBurnout())
                    .discipline(history.getDiscipline())
                    .energyDelta(history.getEnergyDelta())
                    .focusDelta(history.getFocusDelta())
                    .burnoutDelta(history.getBurnoutDelta())
                    .disciplineDelta(history.getDisciplineDelta())
                    .build());
        }
        
        return trends;
    }

    public StateTrendDTO.StateTrendAnalysis analyzeStateTrends(int days) {
        List<StateTrendDTO> trends = getStateTrends(days);
        
        if (trends.isEmpty()) {
            return StateTrendDTO.StateTrendAnalysis.builder()
                    .trends(new ArrayList<>())
                    .avgEnergy(0.0)
                    .avgFocus(0.0)
                    .avgBurnout(0.0)
                    .avgDiscipline(0.0)
                    .energyTrend("stable")
                    .focusTrend("stable")
                    .burnoutTrend("stable")
                    .disciplineTrend("stable")
                    .hasRisingBurnoutRisk(false)
                    .hasFallingGrowthRisk(false)
                    .build();
        }
        
        double avgEnergy = trends.stream().mapToDouble(StateTrendDTO::getEnergy).average().orElse(0);
        double avgFocus = trends.stream().mapToDouble(StateTrendDTO::getFocus).average().orElse(0);
        double avgBurnout = trends.stream().mapToDouble(StateTrendDTO::getBurnout).average().orElse(0);
        double avgDiscipline = trends.stream().mapToDouble(StateTrendDTO::getDiscipline).average().orElse(0);
        
        String energyTrend = calculateTrend(trends, StateTrendDTO::getEnergy);
        String focusTrend = calculateTrend(trends, StateTrendDTO::getFocus);
        String burnoutTrend = calculateTrend(trends, StateTrendDTO::getBurnout);
        String disciplineTrend = calculateTrend(trends, StateTrendDTO::getDiscipline);
        
        boolean hasRisingBurnoutRisk = "up".equals(burnoutTrend) && avgBurnout > 40;
        boolean hasFallingGrowthRisk = "down".equals(energyTrend) && avgEnergy < 50;
        
        return StateTrendDTO.StateTrendAnalysis.builder()
                .trends(trends)
                .avgEnergy(avgEnergy)
                .avgFocus(avgFocus)
                .avgBurnout(avgBurnout)
                .avgDiscipline(avgDiscipline)
                .energyTrend(energyTrend)
                .focusTrend(focusTrend)
                .burnoutTrend(burnoutTrend)
                .disciplineTrend(disciplineTrend)
                .hasRisingBurnoutRisk(hasRisingBurnoutRisk)
                .hasFallingGrowthRisk(hasFallingGrowthRisk)
                .build();
    }

    @Transactional
    public UserState updateStateWithInertia(UserState currentState, 
                                             double energyChange,
                                             double focusChange,
                                             double burnoutChange,
                                             double disciplineChange) {
        Optional<UserState> prevStateOpt = userStateRepository.findPreviousState(currentState.getDate());
        
        if (prevStateOpt.isPresent()) {
            UserState prevState = prevStateOpt.get();
            
            double newEnergy = prevState.getEnergy() * INERTIA_FACTOR + 
                              (prevState.getEnergy() + energyChange) * CHANGE_FACTOR;
            double newFocus = prevState.getFocus() * INERTIA_FACTOR + 
                             (prevState.getFocus() + focusChange) * CHANGE_FACTOR;
            double newBurnout = prevState.getBurnout() * INERTIA_FACTOR + 
                               (prevState.getBurnout() + burnoutChange) * CHANGE_FACTOR;
            double newDiscipline = prevState.getDiscipline() * INERTIA_FACTOR + 
                                  (prevState.getDiscipline() + disciplineChange) * CHANGE_FACTOR;
            
            currentState.setEnergy(newEnergy);
            currentState.setFocus(newFocus);
            currentState.setBurnout(newBurnout);
            currentState.setDiscipline(newDiscipline);
        } else {
            currentState.setEnergy(currentState.getEnergy() + energyChange);
            currentState.setFocus(currentState.getFocus() + focusChange);
            currentState.setBurnout(currentState.getBurnout() + burnoutChange);
            currentState.setDiscipline(currentState.getDiscipline() + disciplineChange);
        }
        
        currentState.clampValues();
        return currentState;
    }

    @Transactional
    public void saveStateHistory(UserState state, 
                                  double energyDelta,
                                  double focusDelta,
                                  double burnoutDelta,
                                  double disciplineDelta) {
        StateHistory history = StateHistory.builder()
                .date(state.getDate())
                .energy(state.getEnergy())
                .focus(state.getFocus())
                .burnout(state.getBurnout())
                .discipline(state.getDiscipline())
                .energyDelta(energyDelta)
                .focusDelta(focusDelta)
                .burnoutDelta(burnoutDelta)
                .disciplineDelta(disciplineDelta)
                .build();
        
        stateHistoryRepository.save(history);
    }

    public UserStateDTO convertToDTO(UserState state) {
        return UserStateDTO.builder()
                .date(state.getDate())
                .energy(state.getEnergy())
                .focus(state.getFocus())
                .burnout(state.getBurnout())
                .discipline(state.getDiscipline())
                .isOverloaded(state.getIsOverloaded())
                .energyStatus(getStatusLabel(state.getEnergy()))
                .focusStatus(getStatusLabel(state.getFocus()))
                .burnoutStatus(getBurnoutStatusLabel(state.getBurnout()))
                .disciplineStatus(getStatusLabel(state.getDiscipline()))
                .energyMultiplier(state.getEnergyMultiplier())
                .focusMultiplier(state.getFocusMultiplier())
                .burnoutMultiplier(state.getBurnoutMultiplier())
                .disciplinePenaltyMultiplier(state.getDisciplinePenaltyMultiplier())
                .build();
    }

    private UserStateDTO getOrCreateStateForDate(LocalDate date) {
        Optional<UserState> stateOpt = userStateRepository.findByDate(date);
        
        if (stateOpt.isPresent()) {
            return convertToDTO(stateOpt.get());
        }
        
        Optional<UserState> prevStateOpt = userStateRepository.findPreviousState(date);
        
        UserState newState = UserState.builder()
                .date(date)
                .isOverloaded(false)
                .build();
        
        if (prevStateOpt.isPresent()) {
            UserState prevState = prevStateOpt.get();
            newState.setEnergy(prevState.getEnergy() + 5);
            newState.setFocus(prevState.getFocus());
            newState.setBurnout(Math.max(0, prevState.getBurnout() - 3));
            newState.setDiscipline(prevState.getDiscipline());
        } else {
            newState.setEnergy(80.0);
            newState.setFocus(60.0);
            newState.setBurnout(10.0);
            newState.setDiscipline(30.0);
        }
        
        newState.clampValues();
        userStateRepository.save(newState);
        
        return convertToDTO(newState);
    }

    private String calculateTrend(List<StateTrendDTO> trends, 
                                   java.util.function.ToDoubleFunction<StateTrendDTO> valueExtractor) {
        if (trends.size() < 2) return "stable";
        
        List<StateTrendDTO> recentTrends = trends.size() > 7 
                ? trends.subList(trends.size() - 7, trends.size()) 
                : trends;
        
        double sumDelta = recentTrends.stream()
                .mapToDouble(t -> {
                    Double delta = getDeltaValue(t, valueExtractor);
                    return delta != null ? delta : 0.0;
                })
                .sum();
        
        if (sumDelta > 5) return "up";
        if (sumDelta < -5) return "down";
        return "stable";
    }

    private Double getDeltaValue(StateTrendDTO trend, 
                                  java.util.function.ToDoubleFunction<StateTrendDTO> valueExtractor) {
        if (valueExtractor == null) return 0.0;
        return 0.0;
    }

    private String getStatusLabel(double value) {
        if (value >= 80) return "excellent";
        if (value >= 60) return "good";
        if (value >= 40) return "moderate";
        if (value >= 20) return "low";
        return "critical";
    }

    private String getBurnoutStatusLabel(double value) {
        if (value >= 80) return "critical";
        if (value >= 60) return "high";
        if (value >= 40) return "moderate";
        if (value >= 20) return "low";
        return "excellent";
    }
}
