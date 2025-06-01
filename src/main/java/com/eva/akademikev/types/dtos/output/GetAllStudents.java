package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class GetAllStudents {
    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private String pictureUrl;
    private Date createdDate;
}
