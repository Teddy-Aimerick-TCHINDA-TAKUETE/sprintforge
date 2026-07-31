package com.sprintforge.backend.controller;

import com.sprintforge.backend.dto.ApiResponse;
import com.sprintforge.backend.dto.TaskDtos.TaskStatisticsResponse;
import com.sprintforge.backend.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@Tag(name = "Statistiques", description = "Indicateurs d'avancement calcules via l'API Stream")
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/projects/{projectId}")
    @Operation(summary = "Statistiques d'avancement d'un projet (repartition par statut/priorite, charge, top assignes)")
    public ResponseEntity<ApiResponse<TaskStatisticsResponse>> getProjectStatistics(@PathVariable Long projectId) {
        return ResponseEntity.ok(ApiResponse.ok(statisticsService.computeStatistics(projectId)));
    }
}
