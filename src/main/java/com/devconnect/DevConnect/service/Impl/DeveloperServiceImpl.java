package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "developerId", "name", "email", "yearsOfExperience", "createdAt", "updatedAt"
    );

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(
            int page,
            int size,
            String sortBy,
            String order
    ) {
        if (page < 0) {
            throw new IllegalArgumentException("Page index must not be negative");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sortBy field: " + sortBy);
        }

        Sort sort = "desc".equalsIgnoreCase(order)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Developer> developerPage = developerRepository.findAll(pageable);
        Page<DeveloperResponseDTO> dtoPage = developerPage.map(DeveloperResponseDTO::from);

        return PageResponseDTO.from(dtoPage);
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill, String name, int count) {
        if (skill == null || skill.isBlank()) {
            throw new IllegalArgumentException("Skill cannot be null or empty");
        }
        if (count < 1 || count > 100) {
            throw new IllegalArgumentException("Count must be between 1 and 100");
        }

        Pageable limit = PageRequest.of(0, count, Sort.by("name").ascending());
        String trimmedSkill = skill.trim();
        List<Developer> matches = (name == null || name.isBlank())
                ? developerRepository.getDeveloperBySkill(trimmedSkill, limit)
                : developerRepository.getDeveloperBySkillAndName(trimmedSkill, name.trim(), limit);

        return matches.stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO dto) {
        if (developerRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Developer", "email", dto.getEmail());
        }
        if (developerRepository.existsByPhoneNumber(dto.getPhoneNumber())) {
            throw new DuplicateResourceException("Developer", "phoneNumber", dto.getPhoneNumber());
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(dto.getName());
        newDeveloper.setEmail(dto.getEmail());
        newDeveloper.setPhoneNumber(dto.getPhoneNumber());
        newDeveloper.setBio(dto.getBio());
        newDeveloper.setLinkedInURL(dto.getLinkedInUrl());
        newDeveloper.setGitHubURL(dto.getGithubUrl());
        newDeveloper.setYearsOfExperience(dto.getYearsOfExperience());

        if (dto.getSkills() != null) {
            newDeveloper.setSkills(resolveSkills(dto.getSkills()));
        }

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO dto) {
        Developer developer = findDeveloperOrThrow(developerId);

        validateUniqueEmailForUpdate(developerId, dto.getEmail());
        validateUniquePhoneForUpdate(developerId, dto.getPhoneNumber());

        developer.setName(dto.getName());
        developer.setEmail(dto.getEmail());
        developer.setPhoneNumber(dto.getPhoneNumber());
        developer.setBio(dto.getBio());
        developer.setGitHubURL(dto.getGithubUrl());
        developer.setLinkedInURL(dto.getLinkedInUrl());
        developer.setYearsOfExperience(dto.getYearsOfExperience());

        if (dto.getSkills() != null) {
            developer.setSkills(resolveSkills(dto.getSkills()));
        } else {
            developer.setSkills(new ArrayList<>());
        }

        Developer savedDeveloper = developerRepository.saveAndFlush(developer);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO dto) {
        Developer developer = findDeveloperOrThrow(developerId);

        if (dto.hasEmail()) {
            requireNonNullField(dto.getEmail(), "email");
            validateUniqueEmailForUpdate(developerId, dto.getEmail());
            developer.setEmail(dto.getEmail());
        }
        if (dto.hasPhoneNumber()) {
            requireNonNullField(dto.getPhoneNumber(), "phoneNumber");
            validateUniquePhoneForUpdate(developerId, dto.getPhoneNumber());
            developer.setPhoneNumber(dto.getPhoneNumber());
        }
        if (dto.hasName()) {
            requireNonNullField(dto.getName(), "name");
            developer.setName(dto.getName());
        }
        if (dto.hasBio()) {
            requireNonNullField(dto.getBio(), "bio");
            developer.setBio(dto.getBio());
        }
        if (dto.hasYearsOfExperience()) {
            requireNonNullField(dto.getYearsOfExperience(), "yearsOfExperience");
            developer.setYearsOfExperience(dto.getYearsOfExperience());
        }
        if (dto.hasGithubUrl()) {
            // Optional nullable field: explicit null clears the value
            developer.setGitHubURL(dto.getGithubUrl());
        }
        if (dto.hasLinkedInUrl()) {
            // Optional nullable field: explicit null clears the value
            developer.setLinkedInURL(dto.getLinkedInUrl());
        }
        if (dto.hasSkills()) {
            // Collection field: explicit null or [] clears skills
            developer.setSkills(dto.getSkills() == null ? new ArrayList<>() : resolveSkills(dto.getSkills()));
        }

        Developer savedDeveloper = developerRepository.saveAndFlush(developer);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    private void requireNonNullField(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException("Field '" + fieldName + "' cannot be set to null");
        }
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void validateUniqueEmailForUpdate(Long developerId, String email) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Developer", "email", email);
        }
    }

    private void validateUniquePhoneForUpdate(Long developerId, String phoneNumber) {
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Developer", "phoneNumber", phoneNumber);
        }
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String raw : skillNames) {
            String trimmed = raw.trim();
            uniqueNames.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
        }

        List<Skill> resolved = new ArrayList<>();
        for (String name : uniqueNames.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name, "General")));
            resolved.add(skill);
        }
        return resolved;
    }
}
