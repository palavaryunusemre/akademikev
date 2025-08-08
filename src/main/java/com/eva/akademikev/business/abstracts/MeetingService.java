package com.eva.akademikev.business.abstracts;

import com.eva.akademikev.types.dtos.output.GetMeetingOutput;
import com.eva.akademikev.types.dtos.output.MeetingRecordOutput;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.response.MeetingRecordResponse;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPathExpressionException;
import java.io.IOException;
import java.util.List;

public interface MeetingService {
    DataResult<?> createMeeting(CreateMeetingRequest request);
    Result<String> rejoinMeeting(ReJoinMeetingRequest request);
    Result<String> joinMeeting(ReJoinMeetingRequest request);
    DataResult<List<GetMeetingOutput>> getMeetings();
    ResponseEntity<?> endMeetingForAll(String meetingId);
    ResponseEntity<?> leaveMeeting(String meetingId);
    DataResult<List<MeetingRecordOutput>> getMeetingRecord();
    DataResult<MeetingRecordResponse> getDirectVideoUrl(Long meetingId);
}
