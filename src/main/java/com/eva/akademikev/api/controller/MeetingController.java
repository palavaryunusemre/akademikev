package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.MeetingService;
import com.eva.akademikev.types.dtos.output.GetMeetingOutput;
import com.eva.akademikev.types.request.CreateMeetingRequest;
import com.eva.akademikev.types.request.GetUserRequest;
import com.eva.akademikev.types.request.ReJoinMeetingRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(MEETING)
@RequiredArgsConstructor
public class MeetingController {
    private final MeetingService meetingService;
    @PostMapping(CREATE_MEETING)
    public ResponseEntity<DataResult<?>> createMeeting(@Valid @RequestBody CreateMeetingRequest request) {
        return ResponseEntity.ok(meetingService.createMeeting(request));
    }
    @PostMapping(TEACHER_REJOIN_MEETING)
    public ResponseEntity<Result<String>> reJoinMeeting(@Valid @RequestBody ReJoinMeetingRequest request) {
        return ResponseEntity.ok(meetingService.rejoinMeeting(request));
    }
    @PostMapping(STUDENT_JOIN_MEETING)
    public ResponseEntity<Result<String>> studentJoinMeeting(@Valid @RequestBody ReJoinMeetingRequest request) {
        return ResponseEntity.ok(meetingService.joinMeeting(request));
    }
    @GetMapping(GET_MEETING)
    public ResponseEntity<DataResult<List<GetMeetingOutput>>> teacherGetMeetings(@Valid GetUserRequest request){
        return ResponseEntity.ok(meetingService.getMeetings(request));
    }
    @RequestMapping(value = END_MEETING + "{meetingId}",  method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<?> endMeetingForAll(@PathVariable String meetingId) {
        return meetingService.endMeetingForAll(meetingId);
    }

    @RequestMapping(value = LEAVE_MEETING + "{meetingId}",  method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<?> leaveMeeting(@PathVariable String meetingId) {
        return meetingService.leaveMeeting(meetingId);
    }

}
