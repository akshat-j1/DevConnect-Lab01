package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository,
                              ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(projectMapper::toResponse).toList();
    }

    @Override
    public ProjectResponseDTO getProjectById(Long id) {
        return projectMapper.toResponse(requireProject(id));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill must not be blank");
        }
        return projectRepository.getProjectsBySkill(skill.trim()).stream().map(projectMapper::toResponse).toList();
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        if (!developerRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found: " + id);
        }
        return projectRepository.getProjectsByDeveloperId(id).stream().map(projectMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        return saveAndMap(projectMapper.toEntity(request));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project project = requireProject(id);
        projectMapper.replace(project, request);
        return saveAndMap(project);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = requireProject(id);
        projectMapper.patch(project, request);
        return saveAndMap(project);
    }

    private Project requireProject(Long id) {
        return projectRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found: " + id));
    }

    private ProjectResponseDTO saveAndMap(Project project) {
        try {
            return projectMapper.toResponse(projectRepository.saveAndFlush(project));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Project conflicts with database constraints", exception);
        }
    }
}
