package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request contract for {@code PUT /api/v1/projects/{id}} (full replacement).
 *
 * <p>All required fields ({@code projectTitle}, {@code description}, {@code ownerId})
 * must be provided. Optional {@code githubUrl} omitted or set to {@code null} is cleared
 * to {@code null}; {@code techStack} omitted or set to {@code null} is cleared to an empty list.</p>
 *
 * <p>Kept separate from {@link CreateProjectRequestDTO} so creation and
 * replacement contracts can evolve independently.</p>
 */
public class UpdateProjectRequestDTO {

    @NotBlank(message = "Project title is required and must not be blank")
    @Size(min = 2, max = 150, message = "Project title must be between 2 and 150 characters")
    private String projectTitle;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotNull(message = "Owner ID is required")
    private Long ownerId;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    private List<@NotBlank(message = "Skill name must not be blank") @Size(max = 100, message = "Skill name must not exceed 100 characters") String> techStack;

    public UpdateProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }
}
