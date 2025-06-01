package com.eva.akademikev.types.response;

public record ScoreAndNetResponse(double score, double net, int correctCount, int inCorrectCount, int blankCount) {
}
