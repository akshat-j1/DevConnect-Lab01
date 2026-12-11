package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMemberRole;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Assigns one existing developer to the project with a membership role.
 * A developer may appear only once in a project membership list.
 */
public class ProjectMemberRequestDTO {

    @NotNull(message = "Member developer ID is required")
    @Positive(message = "Member developer ID must be positive")
    private Long developerId;

    @NotNull(message = "Member role is required")
    private ProjectMemberRole role;

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public ProjectMemberRole getRole() {
        return role;
    }

    public void setRole(ProjectMemberRole role) {
        this.role = role;
    }
}
