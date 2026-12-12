package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Called by services inside a transaction so lazy relationships can be mapped. */
@Component
public class ProjectMapper {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectMapper(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    public Project toEntity(CreateProjectRequestDTO request) {
        Project project = new Project();
        replaceFields(project, request.getProjectTitle(), request.getDescription(), request.getOwnerId(),
                request.getGithubUrl(), request.getTechStackIds(), request.getMembers());
        return project;
    }

    public void replace(Project project, UpdateProjectRequestDTO request) {
        replaceFields(project, request.getProjectTitle(), request.getDescription(), request.getOwnerId(),
                request.getGithubUrl(), request.getTechStackIds(), request.getMembers());
    }

    private void replaceFields(Project project, String title, String description, Long ownerId,
                               String githubUrl, List<Long> skillIds, List<ProjectMemberRequestDTO> members) {
        Developer owner = resolveDeveloper(ownerId);
        List<Skill> skills = resolveSkills(skillIds);
        Map<Long, Membership> memberships = resolveMembers(members);
        project.setProjectTitle(title);
        project.setDescription(description);
        project.setOwner(owner);
        project.setGithubUrl(githubUrl);
        project.setTechStack(skills);
        applyMembers(project, memberships);
    }

    /** Omitted fields and explicit nulls are ignored; supplied lists replace existing relationships. */
    public void patch(Project project, PatchProjectRequestDTO request) {
        // Resolve every supplied ID before changing the managed entity.
        Developer owner = request.getOwnerId() == null ? null : resolveDeveloper(request.getOwnerId());
        List<Skill> skills = request.getTechStackIds() == null ? null : resolveSkills(request.getTechStackIds());
        Map<Long, Membership> members = request.getMembers() == null ? null : resolveMembers(request.getMembers());
        if (request.getProjectTitle() != null) project.setProjectTitle(request.getProjectTitle());
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (owner != null) project.setOwner(owner);
        if (request.getGithubUrl() != null) project.setGithubUrl(request.getGithubUrl());
        if (skills != null) project.setTechStack(skills);
        if (members != null) applyMembers(project, members);
    }

    private Developer resolveDeveloper(Long id) {
        requirePositiveId(id);
        return developerRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found: " + id));
    }

    private List<Skill> resolveSkills(List<Long> ids) {
        if (ids == null) return List.of();
        List<Skill> skills = new ArrayList<>();
        for (Long id : new LinkedHashSet<>(ids)) {
            requirePositiveId(id);
            skills.add(skillRepository.findById(id).orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found: " + id)));
        }
        return skills;
    }

    private Map<Long, Membership> resolveMembers(List<ProjectMemberRequestDTO> requests) {
        Map<Long, Membership> members = new LinkedHashMap<>();
        if (requests == null) return members;
        for (ProjectMemberRequestDTO request : requests) {
            if (request == null || request.getRole() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each member requires a developer ID and role");
            }
            Long id = request.getDeveloperId();
            requirePositiveId(id);
            if (members.containsKey(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer appears more than once in members: " + id);
            }
            members.put(id, new Membership(resolveDeveloper(id), request.getRole()));
        }
        return members;
    }

    private void requirePositiveId(Long id) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Related IDs must be positive and non-null");
        }
    }

    private void applyMembers(Project project, Map<Long, Membership> requested) {
        List<ProjectMember> existing = project.getMembers();
        existing.removeIf(member -> !requested.containsKey(member.getDeveloper().getDeveloperId()));
        Map<Long, ProjectMember> retained = existing.stream().collect(Collectors.toMap(
                member -> member.getDeveloper().getDeveloperId(), Function.identity()));
        requested.forEach((id, assignment) -> {
            ProjectMember member = retained.get(id);
            if (member == null) {
                existing.add(new ProjectMember(assignment.developer(), project, assignment.role()));
            } else {
                // Retain membership identity and its server-managed joinedAt value.
                member.setRole(assignment.role());
            }
        });
    }

    public ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setDescription(project.getDescription());
        response.setOwnerId(project.getOwner().getDeveloperId());
        response.setGithubUrl(project.getGithubUrl());
        response.setTechStackIds(project.getTechStack().stream().map(Skill::getId).distinct().sorted().toList());
        response.setTechStack(project.getTechStack().stream().map(Skill::getName).distinct().sorted().toList());
        response.setMembers(project.getMembers().stream()
                .sorted(Comparator.comparing(member -> member.getDeveloper().getDeveloperId()))
                .map(this::toMemberResponse).toList());
        response.setCreatedAt(project.getCreatedAt());
        return response;
    }

    private ProjectMemberResponseDTO toMemberResponse(ProjectMember member) {
        ProjectMemberResponseDTO response = new ProjectMemberResponseDTO();
        response.setDeveloperId(member.getDeveloper().getDeveloperId());
        response.setRole(member.getRole());
        response.setJoinedAt(member.getJoinedAt());
        return response;
    }

    private record Membership(Developer developer, ProjectMemberRole role) {}
}
