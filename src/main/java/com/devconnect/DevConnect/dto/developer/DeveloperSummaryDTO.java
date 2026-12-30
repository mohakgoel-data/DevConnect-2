package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

/**
 * Bounded summary representation of a {@link Developer} used when referencing
 * a developer from another resource (for example, {@code ProjectResponseDTO.owner})
 * without exposing nested entity graphs or private contact details.
 */
public class DeveloperSummaryDTO {

    private Long id;
    private String name;

    public DeveloperSummaryDTO() {}

    public DeveloperSummaryDTO(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public static DeveloperSummaryDTO from(Developer developer) {
        if (developer == null) {
            return null;
        }
        return new DeveloperSummaryDTO(developer.getDeveloperId(), developer.getName());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
