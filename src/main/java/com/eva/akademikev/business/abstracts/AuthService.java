package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.request.*;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;

public interface AuthService {
    Result signIn(SignInRequest signInRequest);
    DataResult<String> logIn(LogInRequest logInRequest);
    Result<?> validateToken(String authorizationHeader);
    Result<?> createAdmin(SignInRequest signInRequest);
    DataResult<?> processOAuthPostLogin(String idToken);
    Result<String> passwordReset(EmailRequest request);
    Result<String> newPassword(NewPasswordRequest request);
    String verifyEmail(String token);
    Result<String> createTeacher(CreateTeacherRequest request);
    Result<String> updatePassword(UpdatePasswordRequest request);
    Result<String> teacherRecourse(TeacherRecourseRequest request);
    Result<String> logOut();
}
