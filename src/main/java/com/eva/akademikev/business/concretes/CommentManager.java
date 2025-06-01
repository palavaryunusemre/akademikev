package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.CommentService;
import com.eva.akademikev.dataAccess.abstracts.AnswerCommentDao;
import com.eva.akademikev.dataAccess.abstracts.CommentDao;
import com.eva.akademikev.dataAccess.abstracts.TestDao;
import com.eva.akademikev.dataAccess.abstracts.UserDao;
import com.eva.akademikev.types.request.CommentAnswerRequest;
import com.eva.akademikev.types.request.CommentRequest;
import com.eva.akademikev.types.dtos.input.GetCommentAnswerInput;
import com.eva.akademikev.types.dtos.output.CommentAnswerOutput;
import com.eva.akademikev.types.dtos.output.CommentOutput;
import com.eva.akademikev.entities.concretes.AnswerComment;
import com.eva.akademikev.entities.concretes.Comment;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CommentManager implements CommentService {
    private final CommentDao commentDao;
    private final AnswerCommentDao answerCommentDao;
    private final TestDao testDao;
    private final UserDao userDao;

    @Override
    public Result<?> newComment(CommentRequest commentRequest) {
        Comment comment = new Comment();
        comment.setText(commentRequest.getText().trim());
        comment.setTest(testDao.getById(commentRequest.getTestId()));
        comment.setUser(userDao.getUserById(commentRequest.getUserId()));
        commentDao.save(comment);
        return new Result<>(true, 200);
    }

    @Override
    public Result<?> newCommentAnswer(CommentAnswerRequest commentAnswerRequest) {
        AnswerComment answerComment = new AnswerComment();
        answerComment.setText(commentAnswerRequest.getText().trim());
        answerComment.setUser(userDao.getUserById(commentAnswerRequest.getUserId()));
        answerComment.setComment(commentDao.getById(commentAnswerRequest.getCommentId()));
        answerCommentDao.save(answerComment);
        return new Result<>(true, 200);
    }

    @Override
    public DataResult<List<CommentOutput>> getTestCommentsWithAnswers(GetCommentAnswerInput request) {
        List<Object[]> commentsData = commentDao.getTestCommentsWithAnswers(request.getId());
        Map<Integer, CommentOutput> commentResponseMap = new HashMap<>();
        for (Object[] index : commentsData){
            int commentId = (Integer) index[0];
            String commentText = (String) index[1];
            String commentUserName = index[2].toString() +" " +index[3].toString().toUpperCase().substring(0,1)+".";
            CommentOutput commentOutput = commentResponseMap.computeIfAbsent(commentId,
                    k->new CommentOutput(commentUserName,commentId,commentText, new ArrayList<>()));
            if(index[5] != null) {
                String answerUserName = index[4].toString()+" "+index[5].toString().toUpperCase().substring(0,1)+".";
                String answerText = (String) index[6];
                int answerId = (Integer) index[8];
                CommentAnswerOutput answerResponse = new CommentAnswerOutput(answerId,answerUserName,answerText);
                commentOutput.getAnswers().add(answerResponse);
            }
        }
        List<CommentOutput> commentRespons = new ArrayList<>(commentResponseMap.values());
        return new DataResult<>(commentRespons, true, 200);
    }
}
