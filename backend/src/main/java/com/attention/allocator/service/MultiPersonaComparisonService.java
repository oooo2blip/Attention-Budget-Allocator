package com.attention.allocator.service;

import com.attention.allocator.dto.*;
import com.attention.allocator.entity.Persona;
import com.attention.allocator.enums.TaskType;
import com.attention.allocator.repository.PersonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MultiPersonaComparisonService {

    private final PersonaRepository personaRepository;
    private final PersonaService personaService;
    private final AllocationCalculatorService allocationCalculatorService;

    public MultiPersonaComparisonDTO comparePersonas(MultiPersonaComparisonDTO.MultiPersonaCompareRequest request) {
        LocalDate date = request.getDate() != null ? request.getDate() : LocalDate.now();
        
        List<Persona> personas;
        if (request.getPersonaIds() != null && !request.getPersonaIds().isEmpty()) {
            personas = personaRepository.findAllById(request.getPersonaIds());
        } else {
            personas = personaRepository.findAll();
        }
        
        if (personas.size() < 2) {
            throw new RuntimeException("需要至少2个Persona才能进行对比");
        }
        
        List<MultiPersonaComparisonDTO.PersonaAllocationResult> results = new ArrayList<>();
        
        for (Persona persona : personas) {
            AllocationRequestDTO allocationRequest = new AllocationRequestDTO();
            allocationRequest.setDate(date);
            allocationRequest.setPersonaId(persona.getId());
            allocationRequest.setAllocations(request.getAllocations());
            allocationRequest.setGenerateExplanations(request.getGenerateExplanations());
            
            AllocationResultDTO allocationResult = allocationCalculatorService.simulateAllocation(allocationRequest);
            
            PersonaDTO personaDTO = PersonaDTO.fromEntity(persona);
            
            List<String> keyDifferences = calculateKeyDifferences(persona, allocationResult);
            
            MultiPersonaComparisonDTO.PersonaAllocationResult result = 
                    MultiPersonaComparisonDTO.PersonaAllocationResult.builder()
                            .personaId(persona.getId())
                            .personaName(persona.getName())
                            .persona(personaDTO)
                            .allocationResult(allocationResult)
                            .happinessValue(allocationResult.getHappinessValue())
                            .growthValue(allocationResult.getGrowthValue())
                            .burnoutChange(calculateExpectedBurnoutChange(persona, allocationResult))
                            .wasteRate(allocationResult.getWasteRate())
                            .totalAttention(allocationResult.getTotalAttention())
                            .usedAttention(allocationResult.getUsedAttention())
                            .keyDifferences(keyDifferences)
                            .build();
            
            results.add(result);
        }
        
        MultiPersonaComparisonDTO.ComparisonSummary summary = generateComparisonSummary(results);
        
        return MultiPersonaComparisonDTO.builder()
                .date(date)
                .results(results)
                .summary(summary)
                .originalAllocations(request.getAllocations())
                .build();
    }

    private List<String> calculateKeyDifferences(Persona persona, AllocationResultDTO result) {
        List<String> differences = new ArrayList<>();
        
        if (persona.getDelayRewardBias() > 0.7) {
            if (result.getGrowthValue() > 40) {
                differences.add("长期导向人格 + 成长型任务 = 高成长收益");
            } else {
                differences.add("长期导向人格但成长型任务不足");
            }
        }
        
        if (persona.getDelayRewardBias() < 0.3) {
            if (result.getHappinessValue() > 50) {
                differences.add("即时享乐型人格 + 娱乐型任务 = 高快乐体验");
            }
        }
        
        if (persona.getStressSensitivity() > 0.6) {
            differences.add("压力敏感度高，倦怠风险较高");
        }
        
        if (persona.getSelfControl() > 0.7) {
            differences.add("自控力强，更容易坚持长期目标");
        }
        
        if (persona.getCuriosity() > 0.7) {
            differences.add("探索欲强，学习效率可能更高");
        }
        
        return differences;
    }

    private double calculateExpectedBurnoutChange(Persona persona, AllocationResultDTO result) {
        double baseBurnoutChange = 0;
        
        if (result.getUsedAttention() > 80) {
            baseBurnoutChange += (result.getUsedAttention() - 80) * 0.1;
        }
        
        long entertainmentCount = result.getTaskDetails().stream()
                .filter(d -> "娱乐".equals(d.getTaskType()))
                .mapToInt(AllocationResultDTO.TaskAllocationDetail::getAllocatedAmount)
                .sum();
        
        if (entertainmentCount > 40) {
            baseBurnoutChange += 3.0;
        }
        
        baseBurnoutChange *= persona.getBurnoutMultiplier();
        
        return baseBurnoutChange;
    }

    private MultiPersonaComparisonDTO.ComparisonSummary generateComparisonSummary(
            List<MultiPersonaComparisonDTO.PersonaAllocationResult> results) {
        
        if (results.isEmpty()) {
            return MultiPersonaComparisonDTO.ComparisonSummary.builder()
                    .insights(new ArrayList<>())
                    .build();
        }
        
        MultiPersonaComparisonDTO.PersonaAllocationResult highestHappiness = results.stream()
                .max(Comparator.comparing(MultiPersonaComparisonDTO.PersonaAllocationResult::getHappinessValue))
                .orElse(null);
        
        MultiPersonaComparisonDTO.PersonaAllocationResult highestGrowth = results.stream()
                .max(Comparator.comparing(MultiPersonaComparisonDTO.PersonaAllocationResult::getGrowthValue))
                .orElse(null);
        
        MultiPersonaComparisonDTO.PersonaAllocationResult lowestBurnout = results.stream()
                .min(Comparator.comparing(MultiPersonaComparisonDTO.PersonaAllocationResult::getBurnoutChange))
                .orElse(null);
        
        MultiPersonaComparisonDTO.PersonaAllocationResult mostEfficient = results.stream()
                .min(Comparator.comparing(MultiPersonaComparisonDTO.PersonaAllocationResult::getWasteRate))
                .orElse(null);
        
        List<MultiPersonaComparisonDTO.ComparisonInsight> insights = generateInsights(results, 
                highestHappiness, highestGrowth, lowestBurnout, mostEfficient);
        
        return MultiPersonaComparisonDTO.ComparisonSummary.builder()
                .highestHappinessPersona(highestHappiness != null ? highestHappiness.getPersonaName() : null)
                .highestHappinessValue(highestHappiness != null ? highestHappiness.getHappinessValue() : null)
                .highestGrowthPersona(highestGrowth != null ? highestGrowth.getPersonaName() : null)
                .highestGrowthValue(highestGrowth != null ? highestGrowth.getGrowthValue() : null)
                .lowestBurnoutPersona(lowestBurnout != null ? lowestBurnout.getPersonaName() : null)
                .lowestBurnoutValue(lowestBurnout != null ? lowestBurnout.getBurnoutChange() : null)
                .mostEfficientPersona(mostEfficient != null ? mostEfficient.getPersonaName() : null)
                .bestWasteRate(mostEfficient != null ? mostEfficient.getWasteRate() : null)
                .insights(insights)
                .build();
    }

    private List<MultiPersonaComparisonDTO.ComparisonInsight> generateInsights(
            List<MultiPersonaComparisonDTO.PersonaAllocationResult> results,
            MultiPersonaComparisonDTO.PersonaAllocationResult highestHappiness,
            MultiPersonaComparisonDTO.PersonaAllocationResult highestGrowth,
            MultiPersonaComparisonDTO.PersonaAllocationResult lowestBurnout,
            MultiPersonaComparisonDTO.PersonaAllocationResult mostEfficient) {
        
        List<MultiPersonaComparisonDTO.ComparisonInsight> insights = new ArrayList<>();
        
        if (highestHappiness != null && results.size() > 1) {
            double avgHappiness = results.stream()
                    .mapToDouble(MultiPersonaComparisonDTO.PersonaAllocationResult::getHappinessValue)
                    .average().orElse(0);
            
            double diff = highestHappiness.getHappinessValue() - avgHappiness;
            if (diff > 10) {
                insights.add(MultiPersonaComparisonDTO.ComparisonInsight.builder()
                        .type("HAPPINESS")
                        .title("快乐值差异显著")
                        .description(highestHappiness.getPersonaName() + " 的快乐体验明显高于其他Persona")
                        .affectedPersona(highestHappiness.getPersonaName())
                        .impact(String.format("+%.1f 快乐值", diff))
                        .suggestion("这可能与其即时享乐型人格特质有关，考虑平衡长期成长")
                        .build());
            }
        }
        
        if (highestGrowth != null && results.size() > 1) {
            double avgGrowth = results.stream()
                    .mapToDouble(MultiPersonaComparisonDTO.PersonaAllocationResult::getGrowthValue)
                    .average().orElse(0);
            
            double diff = highestGrowth.getGrowthValue() - avgGrowth;
            if (diff > 10) {
                insights.add(MultiPersonaComparisonDTO.ComparisonInsight.builder()
                        .type("GROWTH")
                        .title("成长值优势明显")
                        .description(highestGrowth.getPersonaName() + " 在相同分配下获得了更高的成长")
                        .affectedPersona(highestGrowth.getPersonaName())
                        .impact(String.format("+%.1f 成长值", diff))
                        .suggestion("长期导向型人格特质在成长类任务中具有天然优势")
                        .build());
            }
        }
        
        if (lowestBurnout != null && results.size() > 1) {
            MultiPersonaComparisonDTO.PersonaAllocationResult highestBurnout = results.stream()
                    .max(Comparator.comparing(MultiPersonaComparisonDTO.PersonaAllocationResult::getBurnoutChange))
                    .orElse(null);
            
            if (highestBurnout != null) {
                double diff = highestBurnout.getBurnoutChange() - lowestBurnout.getBurnoutChange();
                if (diff > 2) {
                    insights.add(MultiPersonaComparisonDTO.ComparisonInsight.builder()
                            .type("BURNOUT")
                            .title("倦怠风险差异")
                            .description(highestBurnout.getPersonaName() + " 的倦怠风险显著高于 " + lowestBurnout.getPersonaName())
                            .affectedPersona(highestBurnout.getPersonaName())
                            .impact(String.format("+%.1f 倦怠增量", diff))
                            .suggestion("压力敏感度高的Persona需要更多休息和放松时间")
                            .build());
                }
            }
        }
        
        if (highestHappiness != null && highestGrowth != null && 
            !highestHappiness.getPersonaId().equals(highestGrowth.getPersonaId())) {
            
            double happinessSum = highestHappiness.getHappinessValue() + highestGrowth.getHappinessValue();
            double growthSum = highestHappiness.getGrowthValue() + highestGrowth.getGrowthValue();
            
            if (Math.abs(happinessSum - growthSum) > 20) {
                insights.add(MultiPersonaComparisonDTO.ComparisonInsight.builder()
                        .type("BALANCE")
                        .title("存在人格互补空间")
                        .description(highestHappiness.getPersonaName() + " 侧重快乐，而 " + 
                                   highestGrowth.getPersonaName() + " 侧重成长")
                        .affectedPersona("所有Persona")
                        .impact("不同人格类型在相同分配下产生不同结果")
                        .suggestion("可以考虑结合不同人格特质，找到更平衡的分配策略")
                        .build());
            }
        }
        
        return insights;
    }
}
