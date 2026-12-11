package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.developerMapper = developerMapper;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream().map(developerMapper::toResponse).toList();
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return developerMapper.toResponse(requireDeveloper(developerId));
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill must not be blank");
        }
        return developerRepository.getDeveloperBySkill(skill.trim()).stream()
                .map(developerMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        if (developerRepository.existsByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber())) {
            throw duplicateDeveloper();
        }
        return saveAndMap(developerMapper.toEntity(request));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer developer = requireDeveloper(developerId);
        checkDuplicates(developerId, request.getEmail(), request.getPhoneNumber());
        developerMapper.replace(developer, request);
        return saveAndMap(developer);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = requireDeveloper(developerId);
        String email = request.getEmail() == null ? developer.getEmail() : request.getEmail();
        String phoneNumber = request.getPhoneNumber() == null ? developer.getPhoneNumber() : request.getPhoneNumber();
        checkDuplicates(developerId, email, phoneNumber);
        developerMapper.patch(developer, request);
        return saveAndMap(developer);
    }

    private Developer requireDeveloper(Long developerId) {
        return developerRepository.findById(developerId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found: " + developerId));
    }

    private void checkDuplicates(Long developerId, String email, String phoneNumber) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)
                || developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw duplicateDeveloper();
        }
    }

    private ResponseStatusException duplicateDeveloper() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone number is already in use");
    }

    private DeveloperResponseDTO saveAndMap(Developer developer) {
        try {
            // Flush before mapping so database conflicts and lifecycle timestamps are available here.
            return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer conflicts with database constraints", exception);
        }
    }
}
