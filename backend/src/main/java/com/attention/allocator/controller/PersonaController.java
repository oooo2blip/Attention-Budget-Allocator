package com.attention.allocator.controller;

import com.attention.allocator.dto.ApiResponse;
import com.attention.allocator.dto.PersonaDTO;
import com.attention.allocator.service.PersonaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personas")
@RequiredArgsConstructor
public class PersonaController {

    private final PersonaService personaService;

    @GetMapping
    public ApiResponse<List<PersonaDTO>> getAllPersonas() {
        List<PersonaDTO> personas = personaService.getAllPersonas();
        return ApiResponse.success(personas);
    }

    @GetMapping("/default")
    public ApiResponse<PersonaDTO> getDefaultPersona() {
        PersonaDTO persona = personaService.getDefaultPersona();
        return ApiResponse.success(persona);
    }

    @GetMapping("/{id}")
    public ApiResponse<PersonaDTO> getPersonaById(@PathVariable Long id) {
        return personaService.getPersonaById(id)
                .map(persona -> ApiResponse.success(persona))
                .orElse(ApiResponse.error("Persona 不存在"));
    }

    @PostMapping
    public ApiResponse<PersonaDTO> createPersona(@Valid @RequestBody PersonaDTO.CreatePersonaDTO dto) {
        try {
            PersonaDTO persona = personaService.createPersona(dto);
            return ApiResponse.success("Persona 创建成功", persona);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/presets")
    public ApiResponse<List<PersonaDTO>> createPresets() {
        List<PersonaDTO> personas = personaService.createPresetPersonas();
        return ApiResponse.success("预设 Persona 创建成功", personas);
    }

    @PutMapping("/{id}")
    public ApiResponse<PersonaDTO> updatePersona(@PathVariable Long id,
                                                    @Valid @RequestBody PersonaDTO.CreatePersonaDTO dto) {
        try {
            PersonaDTO persona = personaService.updatePersona(id, dto);
            return ApiResponse.success("Persona 更新成功", persona);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deletePersona(@PathVariable Long id) {
        personaService.deletePersona(id);
        return ApiResponse.success("Persona 已删除", null);
    }
}
