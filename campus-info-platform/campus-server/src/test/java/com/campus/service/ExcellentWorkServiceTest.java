package com.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.common.Result;
import com.campus.entity.ExcellentWork;
import com.campus.mapper.ExcellentWorkMapper;
import com.campus.service.impl.ExcellentWorkServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ExcellentWorkServiceTest {

    @Mock
    private ExcellentWorkMapper excellentWorkMapper;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private ExcellentWorkServiceImpl excellentWorkService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testListPendingWorks() {
        // Arrange
        ExcellentWork work1 = new ExcellentWork();
        work1.setId(1L);
        work1.setStatus(0); // Pending
        
        when(excellentWorkMapper.selectList(any())).thenReturn(Arrays.asList(work1));

        // Act
        Result<List<ExcellentWork>> result = excellentWorkService.list(0, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().size());
        
        verify(excellentWorkMapper).selectList(any());
    }

    @Test
    public void testListApprovedWorksByDefault() {
        // Arrange
        ExcellentWork work1 = new ExcellentWork();
        work1.setId(2L);
        work1.setStatus(1); // Approved
        
        when(excellentWorkMapper.selectList(any())).thenReturn(Arrays.asList(work1));

        // Act
        excellentWorkService.list(null, null, null);

        // Assert
        verify(excellentWorkMapper).selectList(any());
    }
}
