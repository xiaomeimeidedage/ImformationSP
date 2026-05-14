package com.campus.dto;

import com.campus.entity.Assignment;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AssignmentDTO extends Assignment {
    private Boolean isSubmitted;
    private String submissionStatus;
}
