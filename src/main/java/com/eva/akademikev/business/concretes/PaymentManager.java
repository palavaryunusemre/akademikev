package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.PaymentService;
import com.eva.akademikev.dataAccess.abstracts.*;
import com.eva.akademikev.entities.concretes.*;
import com.eva.akademikev.enums.PaymentStatus;
import com.eva.akademikev.services.concretes.ActivateSubscriptionService;
import com.eva.akademikev.services.concretes.CouponService;
import com.eva.akademikev.services.abstracts.EmailService;
import com.eva.akademikev.types.dtos.input.ProductInput;
import com.eva.akademikev.types.request.PaymentCallbackRequest;
import com.eva.akademikev.types.request.StudentSubcriptionRequest;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static com.eva.akademikev.config.CacheConstants.SEARCH_TEACHER;
import static com.eva.akademikev.config.CacheConstants.TEACHERS;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentManager implements PaymentService {
    @Value("${paytr.merchant-id}")
    private String merchantId;
    @Value("${paytr.merchant-key}")
    private String merchantKey;
    @Value("${paytr.merchant-salt}")
    private String merchantSalt;
    @Value("${paytr.success-url}")
    private String successUrl;
    @Value("${paytr.fail-url}")
    private String failUrl;
    @Value("${paytr.card}")
    private String card;
    @Value("${paytr.no-installment}")
    private String noInstallment;
    @Value("${paytr.max-installment}")
    private String maxInstallment;
    @Value("${paytr.currency}")
    private String currency;
    @Value("${paytr.debug-mode}")
    private String debugMode;
    @Value("${paytr.lang}")
    private String lang;
    @Value("${paytr.test-mode}")
    private String testMode;
    @Value("${paytr.token-url}")
    private String tokenURL;

    private final UserDao userDao;
    private final PaymentDao paymentDao;
    private final PaymentClassesDao paymentClassesDao;
    private final ClassesDao classesDao;
    private final ShoppingCartDao shoppingCartDao;
    private final CouponService couponService;
    private final StudentCouponDao studentCouponDao;
    private final EmailService emailService;
    private final ActivateSubscriptionService activateSubscriptionService;
    private final MockExamDao mockExamDao;

    @Override
    public Result<String> generatePaymentToken(StudentSubcriptionRequest request,
                                               List<ProductInput> selectedClass,
                                               double amount) {
        try {
            User user = userDao.getUserById(request.getStudentId());
            String merchantOid = generateOrderId();
            String paymentAmount = convertToPaytrAmount(amount);
            String userBasket = createUserBasket("Akademikev özel ders içeriği.", paymentAmount);
            String paytrToken = generateToken(request.getIpAddress(), merchantOid,
                    user.getEmail(), paymentAmount, userBasket);


            MultiValueMap<String, String> formData = createFormData(request, user, merchantOid,
                    paymentAmount, userBasket, paytrToken);

            String token = sendPaytrRequest(formData);
            savePaymentRecord(merchantOid, amount, request.getStudentId(), selectedClass);

            return new Result<>(true, 200, token);
        } catch (Exception e) {
            log.error("Payment initiation failed", e);
            return new Result<>(false, 5005, "Bir hata oluştu." + e.getMessage());
        }
    }
    @CacheEvict(value = {TEACHERS, SEARCH_TEACHER}, allEntries = true)
    @Override
    public ResponseEntity<String> handlePaymentCallback(PaymentCallbackRequest request) {
        String dataToHash = request.getMerchant_oid() + merchantSalt + request.getStatus() + request.getTotal_amount();
        String calculatedHash = generateHMAC(dataToHash, merchantKey);
        if (!calculatedHash.equals(request.getHash())) {
            return ResponseEntity.badRequest().body("Hash doğrulaması başarısız");
        }
        List<PaymentClasses> payment = paymentClassesDao.findByPaymentsMerchantOid(request.getMerchant_oid());
        UUID studentId = payment.get(0).getPayments().getUsers().getId();
        if (payment == null) {
            return ResponseEntity.badRequest().body("Ödeme bulunamadı");
        }
        if (payment.get(0).getPayments().getStatus() == PaymentStatus.COMPLETED) {
            log.info("Payment with merchantOid: {} already processed, skipping duplicate callback", request.getMerchant_oid());
            return ResponseEntity.ok("OK");
        }
        if (request.getStatus().equals("success")) {
            payment.get(0).getPayments().setStatus(PaymentStatus.COMPLETED);
            for (PaymentClasses product : payment){
                ProductInput productInput = ProductInput.builder()
                        .classes(product.getClasses() != null ? product.getClasses().getId() : null)
                        .mockExam(product.getMockExam() != null ? product.getMockExam().getId() : null)
                        .notes(product.getNotes())
                        .build();
                activateSubscriptionService.activateSubscription(studentId, productInput);
                setShoppingCart(studentId,productInput,payment.get(0).getPayments().getMerchantOid());
            }
            couponService.coupon(studentId);

        } else {
            log.info("failed");
            payment.get(0).getPayments().setStatus(PaymentStatus.FAILED);
        }
        paymentDao.save(payment.get(0).getPayments());
        return ResponseEntity.ok("OK");
    }
    @Override
    public Result<String> verifyPayment(String merchantOid) {
        Optional<Payment> payment = paymentDao.findByMerchantOid(merchantOid);
        if(payment.isPresent())
            return new Result<>(true,200,payment.get().getStatus().toString());
        return new Result<>(false,5005,"Ürün bulunamadı.");
    }

    private String generateOrderId() {
        return "OD" + System.currentTimeMillis() +
                String.format("%04d", new Random().nextInt(10000));
    }
    private String convertToPaytrAmount(double amount) {
        return String.valueOf((int) (amount * 100));
    }
    private String generateToken(String userIp, String merchantOid,
                                 String email, String amount, String userBasket) throws Exception {
        String hashStr = merchantId + userIp + merchantOid + email + amount + userBasket +
                noInstallment + maxInstallment +
                currency + testMode + merchantSalt;

        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(merchantKey.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256");
        sha256_HMAC.init(secretKey);

        return Base64.getEncoder().encodeToString(
                sha256_HMAC.doFinal(hashStr.getBytes(StandardCharsets.UTF_8))
        );
    }
    private String createUserBasket(String productName, String amount) throws Exception {
        JSONArray userBasketArray = new JSONArray();
        JSONObject productInfo = new JSONObject();
        productInfo.put("name", productName);
        productInfo.put("amount", amount);
        productInfo.put("quantity", 1);
        userBasketArray.put(productInfo);
        String jsonString = userBasketArray.toString();
        byte[] encodedBytes = Base64.getEncoder().encode(jsonString.getBytes("UTF-8"));
        return new String(encodedBytes);
    }
    private MultiValueMap<String, String> createFormData(StudentSubcriptionRequest request,
                                                         User user, String merchantOid,
                                                         String amount, String userBasket,
                                                         String paytrToken) {
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("merchant_id", merchantId);
        formData.add("user_ip", request.getIpAddress());
        formData.add("merchant_oid", merchantOid);
        formData.add("email", user.getEmail());
        formData.add("payment_amount", amount);
        formData.add("payment_type", card);
        formData.add("currency", currency);
        formData.add("test_mode", testMode);
        formData.add("no_installment", noInstallment);
        formData.add("max_installment", maxInstallment);
        formData.add("merchant_ok_url", successUrl + merchantOid);
        formData.add("merchant_fail_url", failUrl + merchantOid);
        formData.add("user_name", user.getFirstName() + " " + user.getLastName());
        formData.add("user_basket", userBasket);
        formData.add("user_address", user.getAddress());
        formData.add("user_phone", user.getPhoneNumber());
        formData.add("lang", lang);
        formData.add("debug_on", debugMode);
        formData.add("timeout_limit", "30");
        formData.add("paytr_token", paytrToken);
        return formData;
    }
    private String sendPaytrRequest(MultiValueMap<String, String> formData) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> requestEntity =
                new HttpEntity<>(formData, headers);

        ResponseEntity<String> response = new RestTemplate().postForEntity(
                tokenURL,
                requestEntity,
                String.class
        );
        JSONObject jsonResponse = new JSONObject(response.getBody());
        log.info(jsonResponse.toString());
        if (jsonResponse.has("status") && jsonResponse.getString("status").equals("success")) {
            return jsonResponse.getString("token");
        } else {
            String reason = jsonResponse.has("reason") ?
                    jsonResponse.getString("reason") :
                    "Unknown error";
            throw new Exception("Payment initialization failed: " + reason);
        }
    }
    @Transactional
    private void savePaymentRecord(String merchantOid, double amount,
                                   UUID studentId, List<ProductInput> productInputs) {
        Payment payment = Payment.builder()
                .merchantOid(merchantOid)
                .amount(amount)
                .status(PaymentStatus.PENDING)
                .users(userDao.getUserById(studentId))
                .build();
        paymentDao.saveAndFlush(payment);
        for (ProductInput product : productInputs){
            PaymentClasses paymentClasses = PaymentClasses.builder()
                    .payments(payment)
                    .classes(product.getClasses() != null ? classesDao.findById(product.getClasses()).get() : null)
                    .mockExam(product.getMockExam() != null ? mockExamDao.findById(product.getMockExam()).get() : null)
                    .notes(product.getClasses() != null ? product.getNotes() : null)
                    .build();
            paymentClassesDao.saveAndFlush(paymentClasses);
        }
    }
    private String generateHMAC(String data, String key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hmac = mac.doFinal(data.getBytes());
            return Base64.getEncoder().encodeToString(hmac);
        } catch (Exception e) {
            throw new RuntimeException("Error generating HMAC", e);
        }
    }
    private void setShoppingCart(UUID studentId, ProductInput productInput, String merchantOid){
        if(productInput.getClasses() != null){
            Optional<ShoppingCart> shoppingCart = shoppingCartDao.findByUsersIdAndClassesId(studentId, productInput.getClasses());
            if(shoppingCart.isPresent()){
                shoppingCart.get().setStatus(false);
                shoppingCart.get().setMerchantOid(merchantOid);
                shoppingCartDao.save(shoppingCart.get());
                if(shoppingCart.get().getCoupons() != null){
                    StudentCoupon studentCoupon = studentCouponDao.findByCouponCode(shoppingCart.get().getCoupons().getCouponCode()).get();
                    studentCoupon.setStatus(true);
                    studentCouponDao.save(studentCoupon);
                }
            }
            Optional<Classes> classes = classesDao.findById(productInput.getClasses());
            classes.ifPresent(value -> emailService.sendNewSubscriptionNotification(
                    value.getUser().getEmail(),
                    value.getUser().getFirstName() + " " + value.getUser().getLastName(),
                    value.getClassName()
            ));
        } else if(productInput.getMockExam() != null){
            Optional<ShoppingCart> shoppingCart = shoppingCartDao.findByUsersIdAndMockExamId(studentId,productInput.getMockExam());
            if(shoppingCart.isPresent()){
                shoppingCart.get().setStatus(false);
                shoppingCart.get().setMerchantOid(merchantOid);
                shoppingCartDao.save(shoppingCart.get());
            }
        }
    }
}
