package com.eva.akademikev.services.concretes;

import com.eva.akademikev.dataAccess.abstracts.MeetingDao;
import com.eva.akademikev.entities.concretes.Meeting;
import com.eva.akademikev.types.request.CreateBBBMeetingRequest;
import com.eva.akademikev.types.request.JoinMeetingRequest;
import com.eva.akademikev.types.response.CreateBBBMeetingResponse;
import com.eva.akademikev.types.response.MeetingRecordResponse;
import com.eva.akademikev.utilities.exception.BBBApiException;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.eva.akademikev.config.RestApis.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class BBBMeetingService {
    @Value("${bbb.server.url}")
    private String BBB_SERVER_URL;
    @Value("${bbb.server.secret}")
    private String BBB_SECRET;
    @Value("${bbb.logo}")
    private String logo;
    @Value("${bbb.maxParticipants}")
    private String maxParticipants;
    @Value("${bbb.duration}")
    private String duration;
    private final RestTemplate restTemplate;
    @Value("${spring.application.base-url}")
    private String baseUrl;
    @Value("${frontend.base.url}")
    private String url;
    @Value("${bbb.recordPassword}")
    private String recordPassword;

    private final MeetingDao meetingDao;

    public CreateBBBMeetingResponse createMeeting(CreateBBBMeetingRequest request) {
        Map<String, String> params = new TreeMap<>();
        params.put("attendeePW", request.getAttendeePw());
        params.put("maxParticipants", request.getMaxParticipants());
        params.put("meetingID", request.getMeetingId());
        params.put("moderatorPW", request.getModeratorPw());
        params.put("name", request.getMeetingName());
        params.put("record", String.valueOf(request.isRecordable()));
        params.put("welcome", request.getWelcomeMessage());
        params.put("logoutURL", URLEncoder.encode(baseUrl + MEETING + LEAVE_MEETING + request.getMeetingId(), StandardCharsets.UTF_8));
        params.put("duration", String.valueOf(request.getDuration()));
        params.put("logo",logo);
        params.put("meta_endCallbackUrl", URLEncoder.encode(baseUrl + MEETING + END_MEETING + request.getMeetingId(),StandardCharsets.UTF_8));
        params.put("meta_bbb-origin-server-name", "EVA-AI");
        params.put("meta_bbb-origin", baseUrl);
        params.put("logoutOnEnd", "true");  // Toplantı bitince herkesi çıkar
        params.put("redirectClient", "true"); // Client'ları yönlendir
        params.put("redirect", "true");       // Yönlendirmeyi aktif et

        // Query string oluştur
        String queryString = createQueryString(params);
        // Checksum hesapla
        String checksum = generateChecksum("create", queryString);

        // Final URL oluştur
        String apiUrl = BBB_SERVER_URL + "api/create?" + queryString + "&checksum=" + checksum;

        try {
            ResponseEntity<String> response = restTemplate.getForEntity(apiUrl, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                log.error("BBB API error. Status: {}, Body: {}", response.getStatusCode(), response.getBody());
                throw new BBBApiException("BBB API yanıt vermedi: " + response.getStatusCode());
            }

            return parseCreateResponse(response.getBody());
        } catch (Exception e) {
            log.error("BBB API call failed. URL: {}, Error: {}", apiUrl, e.getMessage());
            throw new BBBApiException("BBB API çağrısı başarısız oldu", e);
        }
    }
    public String getJoinMeetingUrl(JoinMeetingRequest request) {
        try {
            // Parametreleri hazırla
            Map<String, String> params = new TreeMap<>(); // TreeMap kullanarak parametreleri sırala
            params.put("fullName", request.getFullName());
            params.put("meetingID", request.getMeetingId());
            params.put("password", request.getPassword());

            if (request.getUserId() != null) {
                params.put("userID", request.getUserId().toString());
            }

            // Query string oluştur
            String queryString = params.entrySet().stream()
                    .map(entry -> {
                        return entry.getKey() + "=" +
                                URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8);
                    })
                    .collect(Collectors.joining("&"));

            // Join için checksum oluştur
            String checksum = generateChecksum("join", queryString);

            // Final URL'i oluştur
            String joinUrl = BBB_SERVER_URL + "api/join?" + queryString + "&checksum=" + checksum;

            return joinUrl;
        } catch (Exception e) {
            log.error("Error generating join URL", e);
            throw new BBBApiException("Join URL oluşturulamadı", e);
        }
    }
    public boolean isMeetingRunning(String meetingId) {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("meetingID", meetingId);

            String queryString = createQueryString(params);

            String checksum = generateChecksum("isMeetingRunning", queryString);

            String apiUrl = BBB_SERVER_URL + "api/isMeetingRunning?" + queryString + "&checksum=" + checksum;

            ResponseEntity<String> response = restTemplate.getForEntity(apiUrl, String.class);

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(response.getBody())));

            XPath xpath = XPathFactory.newInstance().newXPath();
            String running = getXPathValue(xpath, "//running", doc);

            return "true".equalsIgnoreCase(running);

        } catch (Exception e) {
            log.error("Error checking meeting status", e);
            throw new BBBApiException("Toplantı durumu kontrol edilemedi", e);
        }
    }
    public ResponseEntity<?> leaveMeeting(String meetingId) {
        try {
            Meeting meeting = meetingDao.findByMeetingId(meetingId)
                    .orElseThrow(() -> new EntityNotFoundException("Toplantı bulunamadı: " + meetingId));

            // BBB API'den mevcut katılımcı sayısını al
            String checksum = DigestUtils.sha1Hex("getMeetingInfo" + meetingId + BBB_SECRET);
            String infoUrl = BBB_SERVER_URL + "api/getMeetingInfo?meetingID=" + meetingId + "&checksum=" + checksum;

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> bbbResponse = restTemplate.getForEntity(infoUrl, String.class);

            if (bbbResponse.getStatusCode() == HttpStatus.OK) {
                Document doc = DocumentBuilderFactory.newInstance()
                        .newDocumentBuilder()
                        .parse(new InputSource(new StringReader(bbbResponse.getBody())));

                NodeList participantCountNodes = doc.getElementsByTagName("participantCount");
                if (participantCountNodes.getLength() > 0) {
                    int participantCount = Integer.parseInt(participantCountNodes.item(0).getTextContent());

                    // Eğer toplantıda kimse kalmadıysa toplantıyı kapat
                    if (participantCount <= 1) { // 1 veya daha az katılımcı (ayrılan kişi henüz sayıma dahil olabilir)
                        if(meeting.isActive()){
                            LocalDateTime now = LocalDateTime.now();
                            long durationInMinutes = Duration.between(meeting.getStartTime(), LocalDateTime.now()).toMinutes();
                            meeting.setActive(false);
                            meeting.setEndTime(now);
                            meeting.setDuration(durationInMinutes);
                            meetingDao.save(meeting);
                            log.info("Son katılımcı ayrıldı, toplantı kapatıldı. MeetingId: {}", meetingId);
                        }
                    }
                }
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(URI.create(url + "dashboard"));
            return new ResponseEntity<>(headers, HttpStatus.FOUND);

        } catch (Exception e) {
            log.error("Toplantıdan ayrılma hatası", e);

            String errorMessage = URLEncoder.encode("Toplantıdan ayrılma başarısız", StandardCharsets.UTF_8);
            String errorDetails = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);

            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(URI.create(url + "failed-leave-meeting" +
                    "?error=" + errorMessage +
                    "&details=" + errorDetails));

            return new ResponseEntity<>(headers, HttpStatus.FOUND);
        }
    }
    public ResponseEntity<?> endMeetingForAll(String meetingId) {
        try {
            Meeting meeting = meetingDao.findByMeetingId(meetingId)
                    .orElseThrow(() -> new EntityNotFoundException("Toplantı bulunamadı: " + meetingId));

            String checksum = DigestUtils.sha1Hex("end" + meetingId + BBB_SECRET);
            String endUrl = BBB_SERVER_URL + "api/end?meetingID=" + meetingId + "&checksum=" + checksum;

            ResponseEntity<String> bbbResponse = restTemplate.getForEntity(endUrl, String.class);

            if (bbbResponse.getStatusCode() == HttpStatus.OK) {
                if(meeting.isActive()){
                    LocalDateTime now = LocalDateTime.now();
                    long durationInMinutes = Duration.between(meeting.getStartTime(), LocalDateTime.now()).toMinutes() + meeting.getDuration();
                    meeting.setActive(false);
                    meeting.setEndTime(now);
                    meeting.setDuration(durationInMinutes);
                    meetingDao.save(meeting);
                }

                log.info("Toplantı başarıyla sonlandırıldı. MeetingId: {}", meetingId);

                HttpHeaders headers = new HttpHeaders();
                headers.setLocation(URI.create(url + "meeting-ended"));

                return new ResponseEntity<>(headers, HttpStatus.FOUND);
            } else {
                throw new RuntimeException("BBB toplantı sonlandırma hatası: " + bbbResponse.getBody());
            }
        } catch (Exception e) {
            log.error("Toplantı sonlandırma hatası", e);

            String errorMessage = URLEncoder.encode("Toplantı sonlandırılamadı", StandardCharsets.UTF_8);
            String errorDetails = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);

            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(URI.create(url + "failed-meeting-ended" +
                    "?error=" + errorMessage +
                    "&details=" + errorDetails));

            return new ResponseEntity<>(headers, HttpStatus.FOUND);
        }
    }
    public List<String> getRecordingPlaybackLinks(String meetingId) {
        Map<String, String> params = new HashMap<>();
        params.put("meetingID", meetingId);
        String queryString = createQueryString(params);
        String checksum = generateChecksum("getRecordings", queryString);
        String apiUrl = BBB_SERVER_URL + "api/getRecordings?" + queryString + "&checksum=" + checksum;

        List<String> playbackUrls = new ArrayList<>();
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(apiUrl, String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                return playbackUrls; // Boş liste döner
            }
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(response.getBody())));

            XPath xpath = XPathFactory.newInstance().newXPath();
            String returnCode = (String) xpath.evaluate("//returncode", doc, XPathConstants.STRING);
            if (!"SUCCESS".equalsIgnoreCase(returnCode)) {
                return playbackUrls; // Boş liste döner
            }

            NodeList recordingNodes = (NodeList) xpath.evaluate("//recording", doc, XPathConstants.NODESET);
            for (int i = 0; i < recordingNodes.getLength(); i++) {
                Node recordingNode = recordingNodes.item(i);
                String playbackUrl = (String) xpath.evaluate("playback/format/url", recordingNode, XPathConstants.STRING);
                if (playbackUrl != null && !playbackUrl.trim().isEmpty()) {
                    playbackUrls.add(playbackUrl.trim());
                }
            }
            return playbackUrls;
        } catch (IOException | ParserConfigurationException | SAXException | XPathExpressionException e) {
            return playbackUrls; // Boş liste döner
        }
    }
    public DataResult<MeetingRecordResponse> getDirectVideoUrl(String meetingId) {
        try {
            List<String> playbackUrls = getRecordingPlaybackLinks(meetingId);

            if (playbackUrls.isEmpty()) {
                return new DataResult<>(false,5005,"Bu toplantı için kayıt bulunamadı. Toplantı bittikten sonra kayıtların görünmesi 24 saat sürebilir.");
            }
            String playbackUrl = playbackUrls.get(0);
            MeetingRecordResponse response = MeetingRecordResponse.builder()
                    .session(null)
                    .url(playbackUrl)
                    .build();

            return new DataResult<>(response,true,200);

        } catch (Exception e) {
            log.error("Direkt video URL alınamadı: meetingId={}", meetingId, e);
            return new DataResult<>(false,5005,"Video URL'si alınamadı: " + e.getMessage());
        }
    }
    private String createQueryString(Map<String, String> params) {
        return params.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining("&"));
    }
    private String generateChecksum(String action, String queryString) {
        String raw = action + queryString + BBB_SECRET;
        return DigestUtils.sha1Hex(raw);
    }
    private CreateBBBMeetingResponse parseCreateResponse(String xmlResponse) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // XXE saldırılarını önle
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);

            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(xmlResponse)));

            XPath xpath = XPathFactory.newInstance().newXPath();

            // returnCode değerini al ve logla
            String returnCode = getXPathValue(xpath, "//returncode", doc);

            // Trim edilmiş returnCode'u kontrol et
            String trimmedReturnCode = returnCode != null ? returnCode.trim() : null;

            if (!"SUCCESS".equalsIgnoreCase(trimmedReturnCode)) {
                String messageKey = getXPathValue(xpath, "//messageKey", doc);
                String message = getXPathValue(xpath, "//message", doc);
                log.error("BBB Error: {} - {}", messageKey, message);
                throw new BBBApiException(message);
            }

            CreateBBBMeetingResponse response = new CreateBBBMeetingResponse();
            response.setReturnCode(trimmedReturnCode);
            response.setMeetingId(getXPathValue(xpath, "//meetingID", doc));
            response.setAttendeePassword(getXPathValue(xpath, "//attendeePW", doc));
            response.setModeratorPassword(getXPathValue(xpath, "//moderatorPW", doc));
            response.setCreateTime(LocalDateTime.now());
            return response;

        } catch (Exception e) {
            log.error("Error parsing BBB response, XML content: {}", xmlResponse, e);
            throw new BBBApiException("BBB yanıtı işlenemedi" + e.getMessage(), e);
        }
    }
    private String getXPathValue(XPath xpath, String expression, Object nodeOrDoc) {
        try {
            String value = (String) xpath.evaluate(expression, nodeOrDoc, XPathConstants.STRING);
            return value != null ? value.trim() : null;
        } catch (XPathExpressionException e) {
            log.error("XPath error for expression: {} - {}", expression, e.getMessage(), e);
            return null;
        }
    }
}
