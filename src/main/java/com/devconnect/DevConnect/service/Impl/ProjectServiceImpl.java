package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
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
public class ProjectServiceImpl implements ProjectService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "projectId", "projectTitle", "createdAt"
    );

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<ProjectResponseDTO> getAllProjects(int page, int size, String sortBy, String order) {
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
        Page<Project> projectPage = projectRepository.findAll(pageable);
        Page<ProjectResponseDTO> dtoPage = projectPage.map(ProjectResponseDTO::from);

        return PageResponseDTO.from(dtoPage);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = findProjectOrThrow(id);
        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new IllegalArgumentException("Skill cannot be null or empty");
        }

        return projectRepository.findBySkillNameIgnoreCase(skill.trim())
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }

        return projectRepository.findByOwner_DeveloperId(developerId)
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO dto) {
        Developer owner = findDeveloperOrThrow(dto.getOwnerId());

        Project project = new Project();
        project.setProjectTitle(dto.getProjectTitle());
        project.setDescription(dto.getDescription());
        project.setOwner(owner);
        project.setGithubUrl(dto.getGithubUrl());

        if (dto.getTechStack() != null) {
            project.setTechStack(resolveSkills(dto.getTechStack()));
        }

        Project savedProject = projectRepository.save(project);
        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO dto) {
        Project project = findProjectOrThrow(id);
        Developer owner = findDeveloperOrThrow(dto.getOwnerId());

        project.setProjectTitle(dto.getProjectTitle());
        project.setDescription(dto.getDescription());
        project.setOwner(owner);
        project.setGithubUrl(dto.getGithubUrl());

        if (dto.getTechStack() != null) {
            project.setTechStack(resolveSkills(dto.getTechStack()));
        } else {
            project.setTechStack(new ArrayList<>());
        }

        Project savedProject = projectRepository.saveAndFlush(project);
        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO dto) {
        Project project = findProjectOrThrow(id);

        if (dto.hasProjectTitle()) {
            requireNonNullField(dto.getProjectTitle(), "projectTitle");
            project.setProjectTitle(dto.getProjectTitle());
        }
        if (dto.hasDescription()) {
            requireNonNullField(dto.getDescription(), "description");
            project.setDescription(dto.getDescription());
        }
        if (dto.hasOwnerId()) {
            requireNonNullField(dto.getOwnerId(), "ownerId");
            Developer owner = findDeveloperOrThrow(dto.getOwnerId());
            project.setOwner(owner);
        }
        if (dto.hasGithubUrl()) {
            // Optional nullable field: explicit null clears the value
            project.setGithubUrl(dto.getGithubUrl());
        }
        if (dto.hasTechStack()) {
            // Collection field: explicit null or [] clears tech stack
            project.setTechStack(dto.getTechStack() == null ? new ArrayList<>() : resolveSkills(dto.getTechStack()));
        }

        Project savedProject = projectRepository.saveAndFlush(project);
        return ProjectResponseDTO.from(savedProject);
    }

    private void requireNonNullField(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException("Field '" + fieldName + "' cannot be set to null");
        }
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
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
