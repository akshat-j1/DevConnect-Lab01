package com.devconnect.DevConnect.dto.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

/**
 * Partial update: omitted fields and explicit nulls leave existing values unchanged.
 * Non-null techStackIds and members replace their lists; empty lists clear them.
 * IDs and createdAt are server-controlled and cannot be updated.
 */
public class PatchProjectRequestDTO {
    private String projectTitle;
    private String description;

    @Positive(message = "Owner ID must be positive")
    private Long ownerId;
    private String githubUrl;
    private List<@NotNull @Positive Long> techStackIds;

    @Valid
    private List<@NotNull ProjectMemberRequestDTO> members;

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

    public List<Long> getTechStackIds() {
        return techStackIds;
    }

    public void setTechStackIds(List<Long> techStackIds) {
        this.techStackIds = techStackIds;
    }

    public List<ProjectMemberRequestDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDTO> members) {
        this.members = members;
    }
}
