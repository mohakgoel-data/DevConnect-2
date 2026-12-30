package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request contract for {@code PATCH /api/v1/projects/{id}} (partial update).
 *
 * <p>Field-presence semantics (tracked via setters during JSON deserialization):</p>
 * <ul>
 *   <li><b>Omitted field</b>: left unchanged in the database.</li>
 *   <li><b>Explicit {@code null} on required fields</b>
 *       ({@code projectTitle}, {@code description}, {@code ownerId}):
 *       rejected with {@code 400 Bad Request}.</li>
 *   <li><b>Explicit {@code null} on optional nullable field</b> ({@code githubUrl}):
 *       clears the field to {@code null}.</li>
 *   <li><b>Explicit {@code null} or {@code []} on {@code techStack}</b>:
 *       clears the project's tech stack to an empty list.</li>
 *   <li><b>Non-null value</b>: validated and applied (a missing {@code ownerId}
 *       returns {@code 404 Not Found}).</li>
 * </ul>
 *
 * <p>Server-controlled fields ({@code id}, {@code createdAt}) are excluded.
 * Related owner is referenced by ID ({@code ownerId}) rather than a nested object.</p>
 */
public class PatchProjectRequestDTO {

    @Pattern(regexp = ".*\\S.*", message = "Project title must not be blank")
    @Size(min = 2, max = 150, message = "Project title must be between 2 and 150 characters")
    private String projectTitle;
    private boolean projectTitlePresent;

    @Pattern(regexp = ".*\\S.*", message = "Description must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;
    private boolean descriptionPresent;

    private Long ownerId;
    private boolean ownerIdPresent;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;
    private boolean githubUrlPresent;

    private List<@NotBlank(message = "Skill name must not be blank") @Size(max = 100, message = "Skill name must not exceed 100 characters") String> techStack;
    private boolean techStackPresent;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitlePresent = true;
    }

    public boolean hasProjectTitle() {
        return projectTitlePresent;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionPresent = true;
    }

    public boolean hasDescription() {
        return descriptionPresent;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdPresent = true;
    }

    public boolean hasOwnerId() {
        return ownerIdPresent;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlPresent = true;
    }

    public boolean hasGithubUrl() {
        return githubUrlPresent;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
        this.techStackPresent = true;
    }

    public boolean hasTechStack() {
        return techStackPresent;
    }
}
