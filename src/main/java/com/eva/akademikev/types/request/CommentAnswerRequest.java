package com.eva.akademikev.types.request;

import com.eva.akademikev.entities.concretes.Comment;
import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.utilities.validation.abstracts.EntityExists;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommentAnswerRequest {
    @NotNull(message = "Geçersiz yorum.")
    @EntityExists(entity = Comment.class, message = "Geçersiz yorum.")
    private int commentId;
    @NotNull(message = "Geçersiz kullanıcı.")
    @EntityExists(entity = User.class, message = "Geçersiz kullanıcı.")
    private UUID userId;
    @NotBlank(message = "Yorum giriniz.")
    @NotNull(message = "Yorum giriniz.")
    private String text;
}
