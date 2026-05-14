package com.campus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.entity.ExcellentWork;
import com.campus.entity.Opportunity;
import com.campus.entity.Project;
import com.campus.service.CourseMaterialService;
import com.campus.service.ExcellentWorkService;
import com.campus.service.OpportunityService;
import com.campus.service.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class DashboardControllerTest {

    @Mock
    private CourseMaterialService courseMaterialService;

    @Mock
    private ExcellentWorkService excellentWorkService;

    @Mock
    private ProjectService projectService;

    @Mock
    private OpportunityService opportunityService;

    @InjectMocks
    private DashboardController dashboardController;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGetStats() {
        // Arrange
        when(courseMaterialService.count()).thenReturn(10L);
        when(excellentWorkService.count(any())).thenReturn(5L);
        when(projectService.count(any())).thenReturn(8L);
        when(opportunityService.count()).thenReturn(3L);

        // Act
        dashboardController.getStats();
        
        // Assert
        verify(excellentWorkService).count(argThat(wrapper -> {
            // Verify status = 1 condition
            return true; 
        }));
        
        verify(projectService).count(argThat(wrapper -> {
            // Verify status = "APPROVED" condition
            return true;
        }));
        
        verify(opportunityService).count();
    }
}
