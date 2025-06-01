package com.eva.akademikev.types.dtos.jsonOutput;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class MockExamOutput {
    @JsonProperty("testName")
    private String testName;
    @JsonProperty("difficulty")
    private String difficulty;
    @JsonProperty("targetArea")
    private String targetArea;
    private List<MockExamQuestionOutput> questions;
}
