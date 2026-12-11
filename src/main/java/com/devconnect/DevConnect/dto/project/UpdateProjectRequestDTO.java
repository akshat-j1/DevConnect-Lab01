package com.devconnect.DevConnect.dto.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

/**
 * Full replacement of editable project fields; projectTitle, description and ownerId are required.
 * Omitted/null githubUrl clears the URL; omitted/null techStackIds and members clear their lists.
 * IDs and createdAt remain server-controlled.
 */
public class UpdateProjectRequestDTO {

    @NotBlank(message = "Project title is required")
    private String projectTitle;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Owner ID is required")
    @Positive(message = "Owner ID must be positive")
    private Long ownerId;
    private String githubUrl;
    private List<@NotNull @Positive Long> techStackIds = List.of();

    @Valid
    private List<@NotNull ProjectMemberRequestDTO> members = List.of();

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
