package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.BasketService;
import com.eva.akademikev.dataAccess.abstracts.*;
import com.eva.akademikev.entities.concretes.*;
import com.eva.akademikev.enums.ClassType;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.types.dtos.output.BasketOutput;
import com.eva.akademikev.types.request.AddCartRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BasketManager implements BasketService {
    private final ShoppingCartDao shoppingCartDao;
    private final UserDao userDao;
    private final TeacherLessonDao teacherLessonDao;
    private final TeacherClassTimeDao teacherClassTimeDao;
    private final SubscriptionTypeDao subscriptionTypeDao;
    private final ClassesDao classesDao;
    private final StudentCouponDao studentCouponDao;
    private final CurrentUserService currentUserService;
    private final StudentMockExamDao studentMockExamDao;
    private final MockExamDao mockExamDao;
    private final StudentTeacherDao studentTeacherDao;
    private final EducationPackageSubscriptionDao educationPackageSubscriptionDao;
    private final EducationPackageDao educationPackageDao;
    @Override
    public DataResult<List<BasketOutput>> getItem(UUID id) {
        if (userDao.findById(id).isEmpty())
            return new DataResult<>(false, 5005, "Kullanıcı bulunamadı.");
        List<ShoppingCart> basketOutputs = shoppingCartDao.findByUsersIdAndStatus(id, true);
        List<BasketOutput> result = basketOutputs.stream()
                .map(basket -> {
                    String lessonName = null;
                    double discount = 0;
                    String discountText = "";
                    double discountPrice = 0;
                    double price = 0;
                    Long lessonCount = null;
                    String nickName = null;
                    String productName = null;
                    String subExamName = null;
                    UUID teacherId = null;
                    String productId = null;
                    if(basket.getClasses() != null){
                        productId = String.valueOf(basket.getClasses().getId());
                        teacherId = basket.getClasses().getUser().getId();
                        lessonCount = teacherClassTimeDao.findAllByClassesId(basket.getClasses().getId()).stream().count();
                        SubscriptionType subscriptionType = subscriptionTypeDao.findByClassType(classesDao.findById(basket.getClasses().getId()).get().getClassType()).get();
                        price = lessonCount * subscriptionType.getPrice();
                        nickName = basket.getClasses().getUser().getNickName();
                        productName = basket.getClasses().getClassName();
                        subExamName = basket.getClasses().getSubExam().getName();
                        lessonName = teacherLessonDao.findFirstByUserTeacherId(basket.getClasses().getUser().getId())
                                .map(tl -> tl.getLessonExam().getLesson().getName())
                                .orElse("Ders bulunamadı");
                        if (subscriptionType.getDiscounts() != null && basket.getCoupons() == null) {
                            discount = subscriptionType.getDiscounts().getProportion();
                            discountText = subscriptionType.getDiscounts().getText();
                            discountPrice = price - (price * subscriptionType.getDiscounts().getProportion() / 100);
                        } else if (basket.getCoupons() != null) {
                            discount = 100;
                            discountText = "İndirim kuponu uygulanmıştır.";
                        }
                    } else if(basket.getMockExam() != null) {
                        productName = basket.getMockExam().getName();
                        subExamName = basket.getMockExam().getSubExam().getName();
                        lessonName = basket.getMockExam().getTargetArea();
                        price = basket.getMockExam().getPrice();
                        productId = basket.getMockExam().getId().toString();
                    } else if(basket.getEducationPackage() != null){
                        productName = basket.getEducationPackage().getPackageName();
                        price = basket.getEducationPackage().getPrice();
                        productId = String.valueOf(basket.getEducationPackage().getId());
                    }
                    return new BasketOutput(
                            basket.getId(),
                            nickName,
                            productName,
                            subExamName,
                            lessonName,
                            lessonCount,
                            price,
                            teacherId,
                            productId,
                            discount,
                            discountPrice,
                            discountText,
                            basket.getNotes()
                    );
                })
                .collect(Collectors.toList());
        return new DataResult<>(result, true, 200);
    }
    @Override
    public Result<String> addItem(AddCartRequest request) {
        if(request.getClassId() != null && request.getMockExamId() == null && request.getEducationPackageId() == null){
            return addClasses(request);
        } else if(request.getMockExamId() != null && request.getClassId() == null && request.getEducationPackageId() == null){
            return addMockExam(request);
        } else if(request.getEducationPackageId() != null && request.getClassId() == null && request.getMockExamId()== null){
            return addEducationPackage(request);
        }
        return new Result<>(false, 5005,"Ürün sepete eklenirken bir sorun oluştu.");
    }
    @Override
    public Result<String> deleteItem(Long id) {
        shoppingCartDao.deleteById(id);
        return new Result<>(true, 200);
    }
    @Override
    public Result<String> addCoupon(String coupon) {
        UUID userId = currentUserService.getCurrentUserId();
        Optional<StudentCoupon> studentCoupon = studentCouponDao.findByCouponCode(coupon);
        if (studentCoupon.isEmpty())
            return new Result<>(false, 5005, "Kupon kodu bulunamadı.");
        if (studentCoupon.get().getPaymentClasses() != null || shoppingCartDao.findByCouponsCouponCode(coupon).isPresent())
            return new Result<>(false, 5005, "Kupon kodu daha önce kullanılmıştır.");
        if (coupon.substring(0, 3).equalsIgnoreCase("REH")) {
            List<ShoppingCart> shoppingCarts = shoppingCartDao.findAllByUsersIdAndStatusAndClassesClassType(userId, true, ClassType.INDIVIDUAL);
            if (!shoppingCarts.isEmpty()) {
                boolean hasGuidanceCourse = false;
                for (ShoppingCart cart : shoppingCarts) {
                    if (cart.getCoupons() != null) {
                        continue;
                    }
                    if (teacherLessonDao.findByUserTeacherIdAndLessonExamLessonId(
                            cart.getClasses().getUser().getId(), 14).isPresent()) {
                        cart.setCoupons(studentCoupon.get());
                        shoppingCartDao.save(cart);
                        return new Result<>(true, 200, String.format("Kupon kodunuz %s sınıfına uygulanmıştır.", cart.getClasses().getClassName()));
                    }
                }
                if (!hasGuidanceCourse) {
                    return new Result<>(false, 5005, "Sepetinizde bireysel Koçluk ve rehberlik dersi bulunamadı.");
                }
            } else {
                return new Result<>(false, 5005, "Sepetinizde bireysel Koçluk ve rehberlik dersi bulunamadı.");
            }
        } else {
            List<ShoppingCart> shoppingCarts = shoppingCartDao.findAllByUsersIdAndStatusAndClassesClassType(userId, true, ClassType.INDIVIDUAL);
            if (!shoppingCarts.isEmpty()) {
                boolean hasGuidanceCourse = false;
                for (ShoppingCart cart : shoppingCarts) {
                    if (cart.getCoupons() != null) {
                        continue;
                    }
                    cart.setCoupons(studentCoupon.get());
                    shoppingCartDao.save(cart);
                    return new Result<>(true, 200, String.format("Kupon kodunuz %s sınıfına uygulanmıştır.", cart.getClasses().getClassName()));
                }
                if (!hasGuidanceCourse) {
                    return new Result<>(false, 5005, "Sepetinizde bireysel ders bulunamadı.");
                }
            } else {
                return new Result<>(false, 5005, "Sepetinizde bireysel ders bulunamadı.");
            }
        }
        return new Result<>(false,5005,"Kupon uygulanmadı.");
    }
    private Result<String> addClasses(AddCartRequest request){
        if(studentTeacherDao.findByUserStudentIdAndSubscriptionClassesId(request.getStudentId(),request.getClassId()).isPresent())
            return new Result<>(false,5005,"Bu sınıfa aboneliğiniz mevcut.");
        if (shoppingCartDao.findByUsersIdAndClassesId(request.getStudentId(), request.getClassId()).isPresent())
            return new Result<>(false, 5005, "Bu ürün sepetinizde mevcut.");
        Optional<Classes> classes = classesDao.findById(request.getClassId());
        if(classes.isPresent()){
            String notes = "";
            if (ClassType.INDIVIDUAL.equals(classes.get().getClassType()))
                notes = request.getNotes().trim();
            ShoppingCart shoppingCart = ShoppingCart.builder()
                    .users(userDao.findById(request.getStudentId()).get())
                    .classes(classes.get())
                    .status(true)
                    .notes(notes)
                    .build();
            shoppingCartDao.save(shoppingCart);
            return new Result<>(true,200);
        }
        return new Result<>(false,5005,"Geçersiz sınıf.");
    }
    private Result<String> addMockExam(AddCartRequest request){
        if(studentMockExamDao.findByUsersIdAndMockExamId(request.getStudentId(),request.getMockExamId()).isPresent())
            return new Result<>(false,5005,"Bu deneme sınavı daha önce satın alınmıştır.");
        if(shoppingCartDao.findByUsersIdAndMockExamId(request.getStudentId(),request.getMockExamId()).isPresent())
            return new Result<>(false,5005,"Bu deneme sınavı sepetinizde mevcut.");
        Optional<MockExam> mockExam = mockExamDao.findById(request.getMockExamId());
        if(mockExam.isPresent()){
            ShoppingCart shoppingCart = ShoppingCart.builder()
                    .users(userDao.findById(request.getStudentId()).get())
                    .mockExam(mockExam.get())
                    .status(true)
                    .build();
            shoppingCartDao.save(shoppingCart);
            return new Result<>(true,200);
        }
        return new Result<>(false,5005,"Geçersiz deneme sınavı.");
    }
    private Result<String> addEducationPackage(AddCartRequest request){
        if(educationPackageSubscriptionDao.findByUsersIdAndEducationPackageId(currentUserService.getCurrentUserId(),request.getEducationPackageId()).isPresent())
            return new Result<>(false,5005,"Bu eğitim paketi daha önce satın alınmıştır.");
        if(shoppingCartDao.findByUsersIdAndEducationPackageId(currentUserService.getCurrentUserId(),request.getEducationPackageId()).isPresent())
            return new Result<>(false,5005,"Bu eğitim paketi sepetinizde mevcut.");
        Optional<EducationPackage> educationPackage = educationPackageDao.findById(request.getEducationPackageId());
        if(educationPackage.isPresent()){
            ShoppingCart shoppingCart = ShoppingCart.builder()
                    .users(userDao.findById(request.getStudentId()).get())
                    .educationPackage(educationPackage.get())
                    .status(true)
                    .build();
            shoppingCartDao.save(shoppingCart);
            return new Result<>(true,200);
        }
        return new Result<>(false,5005,"Geçersiz eğitim paketi.");
    }
}