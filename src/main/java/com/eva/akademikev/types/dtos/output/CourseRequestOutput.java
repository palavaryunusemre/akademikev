package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CourseRequestOutput {
    private Long id;
    private String examName;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String notes;
}
