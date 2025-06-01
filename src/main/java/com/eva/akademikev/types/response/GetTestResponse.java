package com.eva.akademikev.types.response;

import com.eva.akademikev.types.dtos.output.GetQuestionOutput;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetTestResponse {
    private int id;
    private String title;
    private String description;
    private boolean draft;
    private int subjectId;
    private List<GetQuestionOutput> questions;
}
