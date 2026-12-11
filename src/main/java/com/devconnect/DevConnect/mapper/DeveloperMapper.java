package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/** Used by services within a transaction, while lazy relationships are accessible. */
@Component
public class DeveloperMapper {

    private final SkillRepository skillRepository;

    public DeveloperMapper(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public Developer toEntity(CreateDeveloperRequestDTO request) {
        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkillIds()));
        return developer;
    }

    /** Replaces editable fields, preserving identity, timestamps and project relationships. */
    public void replace(Developer developer, UpdateDeveloperRequestDTO request) {
        List<Skill> skills = resolveSkills(request.getSkillIds());
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(skills);
    }

    /** Both omitted values and explicit JSON nulls leave existing fields unchanged. */
    public void patch(Developer developer, PatchDeveloperRequestDTO request) {
        // Resolve relationships first so invalid IDs do not partially mutate the entity.
        List<Skill> skills = request.getSkillIds() == null ? null : resolveSkills(request.getSkillIds());
        if (request.getName() != null) developer.setName(request.getName());
        if (request.getEmail() != null) developer.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) developer.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getGithubUrl() != null) developer.setGitHubURL(request.getGithubUrl());
        if (request.getLinkedInUrl() != null) developer.setLinkedInURL(request.getLinkedInUrl());
        if (request.getYearsOfExperience() != null) developer.setYearsOfExperience(request.getYearsOfExperience());
        if (skills != null) developer.setSkills(skills);
    }

    public DeveloperResponseDTO toResponse(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGitHubURL());
        response.setLinkedinUrl(developer.getLinkedInURL());
        List<Skill> skills = developer.getSkills() == null ? List.of() : developer.getSkills();
        response.setSkillIds(skills.stream().map(Skill::getId).distinct().sorted().toList());
        response.setSkills(skills.stream().map(Skill::getName).distinct().sorted().toList());
        response.setActiveProjectCount(developer.getProjectsOwned() == null ? 0 : developer.getProjectsOwned().size());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) return List.of();
        if (skillIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill IDs must be positive and non-null");
        }
        List<Skill> skills = new ArrayList<>();
        for (Long id : new LinkedHashSet<>(skillIds)) {
            skills.add(skillRepository.findById(id).orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found: " + id)));
        }
        return skills;
    }
}
