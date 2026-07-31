package com.sprintforge.backend.mapper;

import com.sprintforge.backend.domain.entity.Project;
import com.sprintforge.backend.dto.ProjectDtos.ProjectResponse;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    public ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getOwner().getUsername(),
                project.getCreatedAt(),
                project.getTasks().size()
        );
    }
}
