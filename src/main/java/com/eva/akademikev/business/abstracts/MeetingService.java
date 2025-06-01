package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.output.GetMeetingOutput;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface MeetingService {
    DataResult<?> createMeeting(CreateMeetingRequest request);
    Result<String> rejoinMeeting(ReJoinMeetingRequest request);
    Result<String> joinMeeting(ReJoinMeetingRequest request);
    DataResult<List<GetMeetingOutput>> getMeetings(GetUserRequest request);
    ResponseEntity<?> endMeetingForAll(String meetingId);
    ResponseEntity<?> leaveMeeting(String meetingId);
}
