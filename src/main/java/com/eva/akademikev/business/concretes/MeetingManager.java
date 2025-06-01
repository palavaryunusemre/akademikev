package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.MeetingService;
import com.eva.akademikev.dataAccess.abstracts.MeetingDao;
import com.eva.akademikev.dataAccess.abstracts.TeacherClassTimeDao;
import com.eva.akademikev.dataAccess.abstracts.UserDao;
import com.eva.akademikev.entities.concretes.Meeting;
import com.eva.akademikev.entities.concretes.TeacherClassTimes;
import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.enums.Roles;
import com.eva.akademikev.services.concretes.BBBMeetingService;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.types.dtos.output.GetMeetingOutput;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.response.CreateBBBMeetingResponse;
import com.eva.akademikev.types.response.MeetingResponse;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MeetingManager implements MeetingService {
    private final BBBMeetingService bbbMeetingService;
    private final UserDao userDao;
    private final MeetingDao meetingDao;
    private final CurrentUserService currentUserService;
    private final TeacherClassTimeDao teacherClassTimeDao;
    @Value("${bbb.duration}")
    private String duration;
    @Value("${frontend.base.url}")
    private String url;
    @Override
    public DataResult<?> createMeeting(CreateMeetingRequest request) {
        if (!meetingDao.findByIsActiveTrueAndTeacher(request.getTeacherId()).isEmpty()) {
            return new DataResult<Object>(false, 5005, "Aktif toplantınız varken başka toplantı başlatamazsınız!.");
        }
        LocalDateTime classTime = teacherClassTimeDao.findById(request.getClassTimeId()).getDate();
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(classTime.minusMinutes(5)) ||
                now.isAfter(classTime.plusMinutes(60))) {
            return new DataResult<>(false, 5005, "Toplantı şimdi başlatılamaz. Geçerli zaman: "+now+" Toplantının başlangınç zamanı: "+classTime);
        }
        Optional<Meeting>  dbMeeting = meetingDao.findByTeacherClassTimesId(request.getClassTimeId());
        TeacherClassTimes teacherClassTimes = teacherClassTimeDao.findById(request.getClassTimeId());
        String maxParticipants = dbMeeting.isPresent()
                ? dbMeeting.get().getParticipants().toString()
                : String.valueOf(teacherClassTimes.getClasses().getQuota() + 1);
        String meetingId = dbMeeting.isPresent()
                ? dbMeeting.get().getMeetingId()
                : "meeting-" + UUID.randomUUID().toString();
        String bbbRequestAttendeePw = dbMeeting.isPresent()
                ? dbMeeting.get().getAttendeePassword()
                : UUID.randomUUID().toString().substring(0, 8);
        String className = dbMeeting.isPresent()
                ? dbMeeting.get().getTeacherClassTimes().getClasses().getClassName()
                : teacherClassTimes.getClasses().getClassName();
        String welcomeMessage = dbMeeting.isPresent()
                ? dbMeeting.get().getWelcomeMessage()
                : className + " derse hoş geldiniz.";
        LocalDateTime startTime = dbMeeting.isPresent()
                ? dbMeeting.get().getStartTime()
                : teacherClassTimes.getDate();
        LocalDateTime endTime = dbMeeting.isPresent()
                ? dbMeeting.get().getEndTime()
                : startTime.plusMinutes(Long.parseLong(duration));
        long durationInMinutes = dbMeeting.isPresent()
                ? dbMeeting.get().getDuration()
                : 0;
        String moderatorPw = dbMeeting.isPresent()
                ? dbMeeting.get().getModeratorPassword()
                : UUID.randomUUID().toString().substring(0, 8);

        LocalDateTime meetingStartTime = LocalDateTime.now();

        CreateBBBMeetingRequest bbbRequest = CreateBBBMeetingRequest.builder()
                .meetingName(URLEncoder.encode(className, StandardCharsets.UTF_8))
                .meetingId(meetingId)
                .moderatorPw(moderatorPw)
                .attendeePw(bbbRequestAttendeePw)
                .recordable(false)
                .welcomeMessage(URLEncoder.encode(welcomeMessage, StandardCharsets.UTF_8))
                .duration(Duration.between(meetingStartTime, endTime).toMinutes())
                .maxParticipants(maxParticipants)
                .build();

        CreateBBBMeetingResponse bbbResponse = bbbMeetingService.createMeeting(bbbRequest);

        if (!"SUCCESS".equals(bbbResponse.getReturnCode())) {
            return new DataResult<>(null, false, 5005);
        }
        if(dbMeeting.isPresent()) {
            dbMeeting.get().setActive(true);
            dbMeeting.get().setStartTime(meetingStartTime);
            meetingDao.save(dbMeeting.get());
            return new DataResult<>(createMeetingResponse(dbMeeting.get()), true, 200);
        }
        Meeting meeting = Meeting.builder()
                .meetingId(meetingId)
                .meetingName(className)
                .moderatorPassword(bbbResponse.getModeratorPassword())
                .attendeePassword(bbbResponse.getAttendeePassword())
                .startTime(meetingStartTime)
                .endTime(endTime)
                .duration(durationInMinutes)
                .isActive(true)
                .teacher(userDao.getUserById(request.getTeacherId()))
                .isRecordable(false)
                .welcomeMessage(welcomeMessage)
                .teacherClassTimes(teacherClassTimes)
                .build();

        Meeting savedMeeting = meetingDao.save(meeting);

        return new DataResult<>(createMeetingResponse(savedMeeting), true, 200);
    }
    @Transactional
    @Override
    public Result<String> rejoinMeeting(ReJoinMeetingRequest request) {
        Meeting meeting = meetingDao.findById(request.getMeetingId())
                .orElseThrow(() -> new RuntimeException("Toplantı bulunamadı"));
        User user = userDao.getUserById(request.getUserId());

        boolean isRunning = bbbMeetingService.isMeetingRunning(meeting.getMeetingId());
        if (!isRunning) {
            meeting.setActive(false);
            meetingDao.save(meeting);
            return new Result<>(false, 5005, "Toplantı aktif değil. Yeni bir toplantı oluşturmanız gerekiyor.");
        }
        meeting.setActive(true);
        meetingDao.save(meeting);
        String joinUrl = bbbMeetingService.getJoinMeetingUrl(JoinMeetingRequest.builder()
                .meetingId(meeting.getMeetingId())
                .fullName(user.getFirstName() + " " + user.getLastName())
                .password(meeting.getModeratorPassword())
                .userId(user.getId())
                .build());
        return new Result<>(true, 200, joinUrl);
    }
    @Transactional
    @Override
    public Result<String> joinMeeting(ReJoinMeetingRequest request) {
        Optional<Meeting> meeting = meetingDao.findById(request.getMeetingId());
        if (meeting.isEmpty()) {
            return new Result<>(false, 5005, "Toplantı aktif değil.");
        }

        User user = userDao.getUserById(request.getUserId());

        boolean isRunning = bbbMeetingService.isMeetingRunning(meeting.get().getMeetingId());
        if (!isRunning) {
            meeting.get().setActive(false);
            meetingDao.save(meeting.get());
            return new Result<>(false, 5005, "Toplantı aktif değil.");
        }

        String joinUrl = bbbMeetingService.getJoinMeetingUrl(JoinMeetingRequest.builder()
                .meetingId(meeting.get().getMeetingId())
                .fullName(user.getFirstName() + " " + user.getLastName())
                .password(meeting.get().getAttendeePassword())
                .userId(user.getId())
                .build());

        return new Result<>(true, 200, joinUrl);
    }
    @Override
    public DataResult<List<GetMeetingOutput>> getMeetings(GetUserRequest request) {
        Roles role = userDao.getUserById(request.getId()).getRole();
        User requestUser = userDao.getUserById(currentUserService.getCurrentUserId());
        if (role == Roles.TEACHER && requestUser.getRole() == Roles.STUDENT) {
            return new DataResult<>(meetingDao.findActiveMeetingsByStudentId(request.getId(), requestUser.getId()), true, 200);
        } else if (role == Roles.TEACHER && requestUser.getRole() == Roles.TEACHER)
            return new DataResult<>(meetingDao.findByIsActiveTrueAndTeacher(request.getId()), true, 200);
        else
            return new DataResult<>(null, false, 5005);
    }
    @Override
    public ResponseEntity<?> leaveMeeting(String meetingId) {
        return bbbMeetingService.leaveMeeting(meetingId);
    }
    @Override
    public ResponseEntity<?> endMeetingForAll(String meetingId) {
        return bbbMeetingService.endMeetingForAll(meetingId);
    }
    private MeetingResponse createMeetingResponse(Meeting meeting){
        JoinMeetingRequest joinRequest = JoinMeetingRequest.builder()
                .meetingId(meeting.getMeetingId())
                .fullName(meeting.getTeacher().getFirstName() + " " + meeting.getTeacher().getLastName())
                .password(meeting.getModeratorPassword())
                .userId(meeting.getTeacher().getId())
                .build();

        String joinUrl = bbbMeetingService.getJoinMeetingUrl(joinRequest);

        return MeetingResponse.builder()
                .id(meeting.getId())
                .meetingId(meeting.getMeetingId())
                .meetingName(meeting.getMeetingName())
                .joinUrl(joinUrl)
                .build();
    }
}
