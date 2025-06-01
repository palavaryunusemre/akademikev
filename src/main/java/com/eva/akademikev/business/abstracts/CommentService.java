package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.request.CommentAnswerRequest;
import com.eva.akademikev.types.request.CommentRequest;
import com.eva.akademikev.types.dtos.input.GetCommentAnswerInput;
import com.eva.akademikev.types.dtos.output.CommentOutput;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

import java.util.List;

public interface CommentService {
    Result<?> newComment(CommentRequest commentRequest);
    Result<?> newCommentAnswer(CommentAnswerRequest commentAnswerRequest);
    DataResult<List<CommentOutput>> getTestCommentsWithAnswers(GetCommentAnswerInput request);
}
