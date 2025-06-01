package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommentAnswerOutput {
    private int answerId;
    private String userName;
    private String text;
}
