package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.CommentService;
import com.eva.akademikev.types.request.CommentAnswerRequest;
import com.eva.akademikev.types.request.CommentRequest;
import com.eva.akademikev.types.dtos.input.GetCommentAnswerInput;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(COMMENT)
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;
    @PostMapping(NEW_COMMENT)
    public ResponseEntity<?> newComment(@Valid @RequestBody CommentRequest request){
        return ResponseEntity.ok(this.commentService.newComment(request));
    }
    @PostMapping(NEW_ANSWER_COMMENT)
    public ResponseEntity<?> newAnswerComment(@Valid @RequestBody CommentAnswerRequest request){
        return ResponseEntity.ok(this.commentService.newCommentAnswer(request));
    }
    @GetMapping(GET_COMMENTS)
    public ResponseEntity<?> getComments(@Valid GetCommentAnswerInput request){
        return ResponseEntity.ok(this.commentService.getTestCommentsWithAnswers(request));
    }
}
