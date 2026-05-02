package com.attention.allocator.service;

import com.attention.allocator.dto.PersonaDTO;
import com.attention.allocator.entity.Persona;
import com.attention.allocator.repository.PersonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PersonaService {

    private final PersonaRepository personaRepository;

    public List<PersonaDTO> getAllPersonas() {
        return personaRepository.findAllByOrderByCreatedAtAsc().stream()
                .map(PersonaDTO::fromEntity)
                .toList();
    }

    public Optional<PersonaDTO> getPersonaById(Long id) {
        return personaRepository.findById(id)
                .map(PersonaDTO::fromEntity);
    }

    public Optional<Persona> getPersonaEntityById(Long id) {
        return personaRepository.findById(id);
    }

    @Transactional
    public PersonaDTO createPersona(PersonaDTO.CreatePersonaDTO dto) {
        if (personaRepository.existsByName(dto.getName())) {
            throw new RuntimeException("Persona 名称已存在");
        }
        
        Persona persona = Persona.builder()
                .name(dto.getName())
                .delayRewardBias(dto.getDelayRewardBias())
                .stressSensitivity(dto.getStressSensitivity())
                .curiosity(dto.getCuriosity())
                .selfControl(dto.getSelfControl())
                .build();
        
        Persona saved = personaRepository.save(persona);
        return PersonaDTO.fromEntity(saved);
    }

    @Transactional
    public PersonaDTO updatePersona(Long id, PersonaDTO.CreatePersonaDTO dto) {
        Persona persona = personaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Persona 不存在"));
        
        if (!persona.getName().equals(dto.getName()) && 
            personaRepository.existsByName(dto.getName())) {
            throw new RuntimeException("Persona 名称已存在");
        }
        
        persona.setName(dto.getName());
        persona.setDelayRewardBias(dto.getDelayRewardBias());
        persona.setStressSensitivity(dto.getStressSensitivity());
        persona.setCuriosity(dto.getCuriosity());
        persona.setSelfControl(dto.getSelfControl());
        
        Persona saved = personaRepository.save(persona);
        return PersonaDTO.fromEntity(saved);
    }

    @Transactional
    public void deletePersona(Long id) {
        personaRepository.deleteById(id);
    }

    public PersonaDTO getDefaultPersona() {
        return personaRepository.findAll().stream()
                .findFirst()
                .map(PersonaDTO::fromEntity)
                .orElseGet(() -> {
                    Persona defaultPersona = Persona.builder()
                            .name("默认用户")
                            .delayRewardBias(0.5)
                            .stressSensitivity(0.5)
                            .curiosity(0.5)
                            .selfControl(0.5)
                            .build();
                    Persona saved = personaRepository.save(defaultPersona);
                    return PersonaDTO.fromEntity(saved);
                });
    }

    public List<PersonaDTO> createPresetPersonas() {
        List<Persona> presets = List.of(
                Persona.builder()
                        .name("学术追求者")
                        .delayRewardBias(0.8)
                        .stressSensitivity(0.3)
                        .curiosity(0.9)
                        .selfControl(0.7)
                        .build(),
                Persona.builder()
                        .name("生活平衡者")
                        .delayRewardBias(0.5)
                        .stressSensitivity(0.5)
                        .curiosity(0.5)
                        .selfControl(0.5)
                        .build(),
                Persona.builder()
                        .name("即时享乐者")
                        .delayRewardBias(0.2)
                        .stressSensitivity(0.6)
                        .curiosity(0.7)
                        .selfControl(0.3)
                        .build(),
                Persona.builder()
                        .name("工作狂")
                        .delayRewardBias(0.7)
                        .stressSensitivity(0.8)
                        .curiosity(0.4)
                        .selfControl(0.8)
                        .build()
        );
        
        for (Persona preset : presets) {
            if (!personaRepository.existsByName(preset.getName())) {
                personaRepository.save(preset);
            }
        }
        
        return getAllPersonas();
    }
}
