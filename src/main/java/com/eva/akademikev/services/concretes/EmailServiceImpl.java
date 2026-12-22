package com.eva.akademikev.services.concretes;

import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.enums.CouponType;
import com.eva.akademikev.services.abstracts.EmailService;
import com.eva.akademikev.types.dtos.output.MeetingNotificationOutput;
import com.eva.akademikev.types.request.MeetingDateUpdateRequest;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.File;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender emailSender;
    private final SpringTemplateEngine templateEngine;
    @Value("${spring.mail.username}")
    private String fromEmail;
    @Value("${app.course-request.notify-email}")
    private String courseRequestNotifyEmail;
    @Value("${app.backup.notify-email}")
    private String backupNotifyEmail;
    @Value("${app.teacher-application.notify-email}")
    private String teacherApplicationNotifyEmail;

    @Override
    public void sendSimpleMessage(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        emailSender.send(message);
    }

    @SneakyThrows
    @Override
    public void sendPasswordResetEmail(String to, String userName, String verificationCode) {
        Context context = new Context();
        context.setVariable("userName", userName);
        context.setVariable("verificationCode", verificationCode);

        String emailContent = templateEngine.process("reset-password-template", context);

        MimeMessage message = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject("Şifre Sıfırlama Kodu");
        helper.setText(emailContent, true);

        emailSender.send(message);
    }

    @SneakyThrows
    @Override
    public void sendVerificationEmail(String to, String userName, String verificationUrl) {
        Context context = new Context();
        context.setVariable("userName", userName);
        context.setVariable("verificationUrl", verificationUrl);

        String emailContent = templateEngine.process("email-verification-template", context);

        MimeMessage message = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject("Email Doğrulama");
        helper.setText(emailContent, true);

        emailSender.send(message);
    }

    public void sendStudentMeetingNotification(MeetingNotificationOutput notification) {
        String from = "info@akademikev.com";
        SimpleMailMessage studentMessage = new SimpleMailMessage();
        studentMessage.setFrom(from);
        studentMessage.setTo(notification.getEmail());
        studentMessage.setSubject("Toplantı Hatırlatması: " + notification.getClassName());
        studentMessage.setText(String.format("""
                        Merhaba %s,
                                
                        %s dersiniz 5 dakika içinde başlayacaktır.
                                
                        Toplantı Adı: %s
                        Başlangıç Saati: %s
                                
                        İyi dersler dileriz.
                        """,
                notification.getFirstName(),
                notification.getClassName(),
                notification.getClassName(),
                notification.getDate().format(DateTimeFormatter.ofPattern("HH:mm"))
        ));
        emailSender.send(studentMessage);
    }

    public void sendTeacherMeetingNotification(MeetingNotificationOutput notification) {
        String from = "info@akademikev.com";
        SimpleMailMessage teacherMessage = new SimpleMailMessage();
        teacherMessage.setFrom(from);
        teacherMessage.setTo(notification.getEmail());
        teacherMessage.setSubject("Toplantı Hatırlatması: " + notification.getClassName());
        teacherMessage.setText(String.format("""
                        Merhaba %s,
                                
                        Vereceğiniz ders 5 dakika içinde başlayacaktır.
                                
                        Toplantı Adı: %s
                        Başlangıç Saati: %s
                                
                        İyi dersler dileriz.
                        """,
                notification.getFirstName(),
                notification.getClassName(),
                notification.getDate().format(DateTimeFormatter.ofPattern("HH:mm"))
        ));
        emailSender.send(teacherMessage);
    }

    @Override
    @SneakyThrows
    public void sendBackUpEmail(String backupFilePath) {
        MimeMessage message = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(fromEmail);
        helper.setTo(backupNotifyEmail);
        helper.setSubject("Veri tabanı yedek");
        helper.setText("Database backup file is attached.");
        File backupFile = new File(backupFilePath);
        helper.addAttachment(backupFile.getName(), backupFile);
        emailSender.send(message);
    }

    @Async
    @Override
    public void sendLessonTimeUpdate(MeetingDateUpdateRequest request) {
        // Tarih formatını özelleştir
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        String formattedOldDate = request.getOldDate().format(formatter);
        String formattedNewDate = request.getNewDate().format(formatter);

        String from = "info@akademikev.com";
        SimpleMailMessage teacherMessage = new SimpleMailMessage();
        teacherMessage.setFrom(from);
        teacherMessage.setTo(request.getEmail());
        teacherMessage.setSubject("Ders Tarihi Değişimi: " + request.getClassName());
        teacherMessage.setText(String.format("""
                        Merhaba %s,
                            
                        %s sınıfına ait %s dersinizin tarihi %s olarak güncellenmiştir.
                            
                        Toplantı Adı: %s
                        Ders Tarihi: %s
                            
                        İyi dersler dileriz.
                        """,
                request.getUserName(),
                request.getClassName(),
                formattedOldDate,
                formattedNewDate,
                request.getClassName(),
                formattedNewDate
        ));
        emailSender.send(teacherMessage);
    }

    @Override
    public void sendTeacherRecourse(String email, String firstName, String lastName, String phoneNumber) {
        String from = "info@akademikev.com";
        SimpleMailMessage teacherMessage = new SimpleMailMessage();
        teacherMessage.setFrom(from);
        teacherMessage.setTo(teacherApplicationNotifyEmail);
        teacherMessage.setSubject("Eğitimci başvurusu");
        teacherMessage.setText(String.format("""
                E-mail adresi: %s
                Ad: %s
                Soyad: %s
                Telefon Numarası: %s
        """,email,firstName,lastName,phoneNumber));
        emailSender.send(teacherMessage);
    }
    @SneakyThrows
    @Override
    public void sendCouponCode(String to, String userName, String couponCode, CouponType couponType) {
        Context context = new Context();
        context.setVariable("userName", userName);
        context.setVariable("coupon", couponCode);
        String emailContent = null;
        if(CouponType.GENERAL.equals(couponType)){
            emailContent = templateEngine.process("general-coupon-template", context);
        }
        else if (CouponType.SPECIAL.equals(couponType)) {
            emailContent = templateEngine.process("reh-coupon-template", context);
        }
        MimeMessage message = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject("Akademikev Kupon Kodunuz");
        helper.setText(emailContent, true);

        emailSender.send(message);

    }
    @SneakyThrows
    @Override
    public void sendNewSubscriptionNotification(String to, String userName, String className) {
        Context context = new Context();
        context.setVariable("userName", userName);
        context.setVariable("className", className);
        String emailContent = templateEngine.process("new-subscription-template", context);
        MimeMessage message = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject("Yeni abonelik bildirimi");
        helper.setText(emailContent, true);

        emailSender.send(message);
    }

    @Override
    public void sendCourseRequest(User user, String exam, String note) {
        String from = "info@akademikev.com";
        SimpleMailMessage teacherMessage = new SimpleMailMessage();
        teacherMessage.setFrom(from);
        teacherMessage.setTo(courseRequestNotifyEmail);
        teacherMessage.setSubject("Kurs talebi bildirimi");
        teacherMessage.setText(String.format("""
                Talepte bulunan öğrenci bilgileri:
                
                E-mail adresi: %s
                Ad Soyad: %s
                Telefon Numarası: %s
                Sınav: %s
                Öğrencinin Notu: %s
        """,user.getEmail(),user.getFirstName()+" "+user.getLastName(),user.getPhoneNumber(),exam,note));
        emailSender.send(teacherMessage);
    }

    @Override
    public void sendErrorMessage(String message) {
        String from = "info@akademikev.com";
        SimpleMailMessage teacherMessage = new SimpleMailMessage();
        teacherMessage.setFrom(from);
        teacherMessage.setTo("error@akademikev.com");
        teacherMessage.setSubject("5000 hatası alındı.");
        teacherMessage.setText(String.format("""
                Hata detayları:
                %s
        """,message));
        emailSender.send(teacherMessage);
    }
    @SneakyThrows
    @Override
    public void sendCustomTestSuccessNotification(User user, String testName) {
        Context context = new Context();
        context.setVariable("userName", user.getFirstName()+" "+user.getLastName());
        context.setVariable("testName", testName);
        String emailContent = templateEngine.process("custom-test-success-template", context);
        MimeMessage message = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(user.getEmail());
        helper.setSubject("Testiniz oluşturulmuştur.");
        helper.setText(emailContent, true);

        emailSender.send(message);
    }

    @Override
    @SneakyThrows
    public void sendCustomTestErrorNotification(User user, String error) {
        Context context = new Context();
        context.setVariable("userName", user.getFirstName()+" "+user.getLastName());
        context.setVariable("error", error);
        String emailContent = templateEngine.process("custom-test-error-template", context);
        MimeMessage message = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(user.getEmail());
        helper.setSubject("Testiniz oluşturulamadı!");
        helper.setText(emailContent, true);

        emailSender.send(message);
    }
}
