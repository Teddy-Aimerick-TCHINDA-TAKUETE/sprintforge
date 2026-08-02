package com.sprintforge.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sprintforge.backend.domain.entity.Project;
import com.sprintforge.backend.domain.entity.User;
import com.sprintforge.backend.dto.ProjectDtos.CreateProjectRequest;
import com.sprintforge.backend.dto.ProjectDtos.ProjectResponse;
import com.sprintforge.backend.exception.DuplicateResourceException;
import com.sprintforge.backend.exception.ResourceNotFoundException;
import com.sprintforge.backend.mapper.ProjectMapper;
import com.sprintforge.backend.repository.ProjectRepository;
import com.sprintforge.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMapper projectMapper;

    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request, String ownerUsername) {
        if (projectRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("Un projet nomme '%s' existe deja".formatted(request.name()));
        }

        User owner = userRepository.findByUsername(ownerUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", ownerUsername));

        Project project = Project.builder()
                .name(request.name())
                .description(request.description())
                .owner(owner)
                .build();

        return projectMapper.toResponse(projectRepository.save(project));
    }

    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    public ProjectResponse getProjectById(Long id) {
        return projectMapper.toResponse(findProjectOrThrow(id));
    }

    @Transactional
    public void deleteProject(Long id) {
        Project project = findProjectOrThrow(id);
        projectRepository.delete(project);
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projet", id));
    }
}
