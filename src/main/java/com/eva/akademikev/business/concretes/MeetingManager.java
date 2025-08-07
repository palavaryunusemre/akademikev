package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.MeetingService;
import com.eva.akademikev.dataAccess.abstracts.*;
import com.eva.akademikev.entities.concretes.*;
import com.eva.akademikev.enums.Roles;
import com.eva.akademikev.services.concretes.BBBMeetingService;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.types.dtos.output.GetMeetingOutput;
import com.eva.akademikev.types.dtos.output.MeetingRecordOutput;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.response.CreateBBBMeetingResponse;
import com.eva.akademikev.types.response.MeetingResponse;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPathExpressionException;
import java.io.IOException;
import java.net.CookieManager;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MeetingManager implements MeetingService {
    private final BBBMeetingService bbbMeetingService;
    private final UserDao userDao;
    private final MeetingDao meetingDao;
    private final CurrentUserService currentUserService;
    private final TeacherClassTimeDao teacherClassTimeDao;
    private final StudentTeacherDao studentTeacherDao;
    private final TeacherLessonDao teacherLessonDao;
    private final EducationPackageLessonTimeDao educationPackageLessonTimeDao;
    private final EducationPackageSubscriptionDao educationPackageSubscriptionDao;
    @Value("${bbb.duration}")
    private String duration;
    @Value("${frontend.base.url}")
    private String url;
    @Override
    public DataResult<?> createMeeting(CreateMeetingRequest request) {
        if (!meetingDao.findByIsActiveTrueAndTeacher(request.getTeacherId()).isEmpty()) {
            return new DataResult<>(false, 5005, "Aktif toplantınız varken başka toplantı başlatamazsınız!.");
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy 'Saat' HH:mm", new Locale("tr", "TR"));
        if(request.getClassTimeId() != null){
            Optional<TeacherClassTimes> classTimes = teacherClassTimeDao.findById(request.getClassTimeId());
            if(classTimes.isEmpty()){
                return new DataResult<>(false,5005,"Geçersiz ders!");
            } else {
                LocalDateTime classTime = classTimes.get().getDate();
                LocalDateTime now = LocalDateTime.now();
                if (now.isBefore(classTime.minusMinutes(5)) ||
                        now.isAfter(classTime.plusMinutes(60))) {
                    return new DataResult<>(false, 5005,
                            "Ders başlangıç zamanı: "+classTime.format(formatter)+" Ders bitiş zamanı: "
                                    + classTime.plusMinutes(Long.parseLong(duration)).format(formatter)
                                    +" Dersi başlangıç saatinden 5 dakika önce ve bitiş saatinden önce başlatabilirsiniz!");
                }
                Optional<Meeting> meeting = meetingDao.findByTeacherClassTimesId(request.getClassTimeId());
                return createMeetingMethod(
                        classTimes.get(),
                        null,
                        meeting.orElse(null),
                        classTimes.get().getClasses().getQuota(),
                        classTimes.get().getClasses().getClassName(),
                        classTimes.get().getDate(),
                        duration,
                        request.getTeacherId()
                );
            }
        } else if(request.getEducationPackageLessonTimeId() != null){
            Optional<EducationPackageLessonTime> educationPackageLessonTime = educationPackageLessonTimeDao.findById(request.getEducationPackageLessonTimeId());
            if(educationPackageLessonTime.isEmpty())
                return new DataResult<>(false,5005,"Geçersiz ders!");
            else {
                LocalDateTime classTime = educationPackageLessonTime.get().getTime();
                LocalDateTime now = LocalDateTime.now();
                if (now.isBefore(classTime.minusMinutes(5)) ||
                        now.isAfter(classTime.plusMinutes(educationPackageLessonTime.get().getEducationPackageClasses().getLessonTime()))) {
                    return new DataResult<>(false, 5005,  "Ders başlangıç zamanı: " + classTime.format(formatter) + " Ders bitiş zamanı: "
                            + classTime.plusMinutes(educationPackageLessonTime.get().getEducationPackageClasses().getLessonTime()).format(formatter)
                            +" Dersi başlangıç saatinden 5 dakika önce ve bitiş saatinden önce başlatabilirsiniz!");
                }
                Optional<Meeting> meeting = meetingDao.findByEducationPackageLessonTimeId(request.getEducationPackageLessonTimeId());
                return createMeetingMethod(
                        null,
                        educationPackageLessonTime.get(),
                        meeting.orElse(null),
                        educationPackageLessonTime.get().getEducationPackageClasses().getQuota(),
                        educationPackageLessonTime.get().getEducationPackageClasses().getName(),
                        educationPackageLessonTime.get().getTime(),
                        educationPackageLessonTime.get().getEducationPackageClasses().getLessonTime().toString(),
                        request.getTeacherId()
                );
            }
        } else {
            return new DataResult<>(false, 5005,"Toplantı oluşturulamadı!");
        }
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
            return new Result<>(false, 5005, "Geçersiz toplantı!");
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
    public DataResult<List<GetMeetingOutput>> getMeetings() {
        Optional<User> requestUser = userDao.findById(currentUserService.getCurrentUserId());
        if(requestUser.isEmpty())
            return new DataResult<>(false,5005,"Geçersiz kullanıcı!");
        if (requestUser.get().getRole() == Roles.STUDENT) {
            List<Object[]> results = meetingDao.findAllActiveMeetingsByStudentIdWithSubscriptionCheck(requestUser.get().getId());

            List<GetMeetingOutput> outputs =  results.stream()
                    .map(row -> new GetMeetingOutput(
                            ((Number) row[0]).longValue(),           // id
                            (String) row[1],                         // meeting_name
                            row[2] != null ? ((Number) row[2]).intValue() : null, // teacher_class_times
                            row[3] != null ? ((Number) row[3]).longValue() : null, // education_package_lesson_time
                            UUID.fromString(row[4].toString()),      // teacher_id
                            (String) row[5],                       // teacher_name
                            row[6] != null ? ((java.sql.Timestamp) row[6]).toLocalDateTime() : null
                    ))
                    .collect(Collectors.toList());
            return new DataResult<>(outputs, true, 200);
        } else if (requestUser.get().getRole() == Roles.TEACHER)
            return new DataResult<>(meetingDao.findByIsActiveTrueAndTeacher(requestUser.get().getId()), true, 200);
        else
            return new DataResult<>(null, false, 5005);
    }
    @Override
    public ResponseEntity<?> leaveMeeting(String meetingId) {
        return bbbMeetingService.leaveMeeting(meetingId);
    }
    @Override
    public DataResult<List<MeetingRecordOutput>> getMeetingRecord(){
        UUID userId = currentUserService.getCurrentUserId();
        if (userId == null)
            return new DataResult<>(false, 5005, "Geçersiz kullanıcı!");

        Optional<User> user = userDao.findById(userId);
        if (user.isEmpty())
            return new DataResult<>(false, 5005, "Geçersiz kullanıcı!");
        List<StudentTeacher> studentTeachers = studentTeacherDao.findAllByUserStudentId(user.get().getId());
        Set<Integer> classIds = studentTeachers.stream()
                .map(StudentTeacher::getSubscription)
                .filter(subscription -> subscription != null && subscription.getClasses() != null)
                .map(Subscription::getClasses)
                .map(Classes::getId)
                .collect(Collectors.toSet());
        List<Meeting> meetings = classIds.stream()
                .flatMap(classId -> meetingDao.findAllByTeacherClassTimesClassesId(classId).stream())
                .toList();
        List<MeetingRecordOutput> outputs = new ArrayList<>();
        for (Meeting meeting : meetings) {
            List<String> link = bbbMeetingService.getRecordingPlaybackLinks(meeting.getMeetingId());
            if (!link.isEmpty()) {
                MeetingRecordOutput output = MeetingRecordOutput.builder()
                        .id(meeting.getId())
                        .meetingName(meeting.getMeetingName())
                        .duration(meeting.getDuration())
                        .lessonName(teacherLessonDao.findFirstByUserTeacherId(meeting.getTeacher().getId()).get().getLessonExam().getLesson().getName())
                        .examName(meeting.getTeacherClassTimes().getClasses().getSubExam().getName())
                        .teacherName(meeting.getTeacher().getNickName())
                        .className(meeting.getTeacherClassTimes().getClasses().getClassName())
                        .meetingTime(meeting.getStartTime())
                        .build();
                outputs.add(output);
            }
        }
        return new DataResult<>(outputs,true, 200);
    }
    @Override
    public Result<String> getDirectVideoUrl(Long meetingId) {
        Optional<User> user = userDao.findById(currentUserService.getCurrentUserId());
        if(user.isEmpty())
            return new Result<>(false,5005,"Geçersiz kullanıcı!");
        Optional<Meeting> meeting = meetingDao.findById(meetingId);
        if (meeting.isPresent()) {
            if(meeting.get().getTeacherClassTimes() != null)
                if(studentTeacherDao.findByUserStudentIdAndSubscriptionClassesId(user.get().getId(),meeting.get().getTeacherClassTimes().getClasses().getId()).isEmpty())
                    return new Result<>(false,5005,"Geçersiz kayıt!");
            else if(meeting.get().getEducationPackageLessonTime() != null)
                if(educationPackageSubscriptionDao.findByEducationPackageClassesIdAndUsersId(meeting.get().getEducationPackageLessonTime().getEducationPackageClasses().getId(), user.get().getId()).isEmpty())
                    return new Result<>(false,5005,"Geçersiz kayıt!");

            return bbbMeetingService.getDirectVideoUrl(meeting.get().getMeetingId());
        }
        return new Result<>(false,5005,"Geçersiz kayıt!");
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
    private DataResult<?> createMeetingMethod(TeacherClassTimes teacherClassTimes, EducationPackageLessonTime educationPackageLessonTime,
                                              Meeting meeting,Integer quota,
                                              String requestClassName, LocalDateTime sTime,String duration,UUID teacherId){

        String maxParticipants = meeting != null
                ? meeting.getParticipants().toString()
                : String.valueOf(quota + 1);
        String meetingId = meeting != null
                ? meeting.getMeetingId()
                : "meeting-" + UUID.randomUUID().toString();
        String bbbRequestAttendeePw = meeting != null
                ? meeting.getAttendeePassword()
                : UUID.randomUUID().toString().substring(0, 8);
        String welcomeMessage = meeting !=null
                ? meeting.getWelcomeMessage()
                : requestClassName + " derse hoş geldiniz.";
        LocalDateTime endTime = sTime.plusMinutes(Long.parseLong(duration));
        long durationInMinutes = meeting != null
                ? meeting.getDuration()
                : 0;
        String moderatorPw = meeting != null
                ? meeting.getModeratorPassword()
                : UUID.randomUUID().toString().substring(0, 8);

        LocalDateTime meetingStartTime = LocalDateTime.now();

        CreateBBBMeetingRequest bbbRequest = CreateBBBMeetingRequest.builder()
                .meetingName(URLEncoder.encode(requestClassName, StandardCharsets.UTF_8))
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
        if(meeting != null) {
            meeting.setActive(true);
            meeting.setStartTime(meetingStartTime);
            meetingDao.save(meeting);
            return new DataResult<>(createMeetingResponse(meeting), true, 200);
        }
        Meeting newMeeting = Meeting.builder()
                .meetingId(meetingId)
                .meetingName(requestClassName)
                .moderatorPassword(bbbResponse.getModeratorPassword())
                .attendeePassword(bbbResponse.getAttendeePassword())
                .startTime(meetingStartTime)
                .endTime(endTime)
                .duration(durationInMinutes)
                .isActive(true)
                .teacher(userDao.getUserById(teacherId))
                .isRecordable(false)
                .welcomeMessage(welcomeMessage)
                .teacherClassTimes(teacherClassTimes)
                .educationPackageLessonTime(educationPackageLessonTime)
                .build();

        Meeting savedMeeting = meetingDao.save(newMeeting);
        return new DataResult<>(createMeetingResponse(savedMeeting), true, 200);
    }
}
