package com.eva.akademikev.types.dtos.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommentOutput {
    private String userName;
    private int commentId;
    private String text;
    private List<CommentAnswerOutput> answers;
}
