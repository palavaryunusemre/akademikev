package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.CouponService;
import com.eva.akademikev.dataAccess.abstracts.ShoppingCartDao;
import com.eva.akademikev.dataAccess.abstracts.StudentCouponDao;
import com.eva.akademikev.dataAccess.abstracts.TeacherLessonDao;
import com.eva.akademikev.dataAccess.abstracts.UserDao;
import com.eva.akademikev.entities.concretes.ShoppingCart;
import com.eva.akademikev.entities.concretes.StudentCoupon;
import com.eva.akademikev.entities.concretes.User;
import com.eva.akademikev.enums.ClassType;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.types.dtos.output.CouponOutput;
import com.eva.akademikev.types.request.CouponCreateRequest;
import com.eva.akademikev.types.request.CreateTeacherCouponRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;


@Service
@RequiredArgsConstructor
public class CouponManager implements CouponService {
    private final CurrentUserService currentUserService;
    private final StudentCouponDao studentCouponDao;
    private final ShoppingCartDao shoppingCartDao;
    private final TeacherLessonDao teacherLessonDao;
    private final UserDao userDao;
    private static final int COUPON_LENGTH = 5;
    private final Random random = new Random();
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    @Override
    public Result<String> addCoupon(String coupon) {
        UUID userId = currentUserService.getCurrentUserId();
        Optional<StudentCoupon> studentCoupon = studentCouponDao.findByCouponCode(coupon);
        if (studentCoupon.isEmpty())
            return new Result<>(false, 5005, "Kupon kodu bulunamadı.");
        if (studentCoupon.get().getPaymentClasses() != null || shoppingCartDao.findByCouponsCouponCode(coupon).isPresent())
            return new Result<>(false, 5005, "Kupon kodu daha önce kullanılmıştır.");
        if(coupon.length() == 10)
            return teacherCouponControl(studentCoupon.get(),userId);
        else if (coupon.substring(0, 3).equalsIgnoreCase("REH"))
            return rehCouponControl(studentCoupon.get(),userId);
        else if (coupon.substring(0, 2).equalsIgnoreCase("AK"))
            return groupCouponControl(studentCoupon.get(),userId);
        else
            return individualCouponControl(studentCoupon.get(),userId);
    }
    @Override
    public DataResult<List<CouponOutput>> createCoupon(CouponCreateRequest request) {
        if (request.getCount() == null || request.getCount() <= 0) {
            return new DataResult<>(false, 5005, "Üretilecek kupon sayısı en az 1 olmalıdır!");
        }
        if(ClassType.GROUP.toString().equals(request.getClassType()))
            return createCouponMethod(request.getCount(), "AK");
        else
            return createCouponMethod(request.getCount(), "");
    }
    @Override
    public DataResult<List<CouponOutput>> createTeacherCoupon(CreateTeacherCouponRequest request) {
        Optional<User> teacher = userDao.findById(request.getTeacherId());
        if(teacher.isEmpty())
            return new DataResult<>(false,5005,"Geçersiz öğretmen bilgisi!");
        if(teacher.get().getCouponCode() == null ||  teacher.get().getCouponCode().isEmpty())
            return new DataResult<>(false,5005,"Öğretmen için kupon anahtarı tanımlanmamıştır! Kupon anahtarını kontrol ediniz.");
        return createCouponMethod(request.getCount(),teacher.get().getCouponCode());
    }
    private DataResult<List<CouponOutput>> createCouponMethod(Integer count, String key){
        List<StudentCoupon> coupons = new ArrayList<StudentCoupon>();
        List<CouponOutput> outputs = new ArrayList<CouponOutput>();
        Set<String> existingCoupons = new HashSet<>();

        for (long i = 0; i < count; i++) {
            String coupon = null;
            do {
                StringBuilder sb = new StringBuilder(COUPON_LENGTH);
                for (int j = 0; j < COUPON_LENGTH; j++) {
                    int randomIndex = random.nextInt(CHARS.length());
                    sb.append(CHARS.charAt(randomIndex));
                }
                coupon = key + sb.toString();

            } while (studentCouponDao.findByCouponCode(coupon).isPresent() ||
                    existingCoupons.contains(coupon));

            existingCoupons.add(coupon);
            coupons.add(StudentCoupon.builder()
                    .couponCode(coupon)
                    .status(false)
                    .build());
            outputs.add(CouponOutput.builder()
                    .id(i)
                    .code(coupon)
                    .build());
        }
        studentCouponDao.saveAll(coupons);
        return new DataResult<>(outputs,true,200);
    }
    private Result<String> teacherCouponControl(StudentCoupon coupon,UUID studentId){
        Optional<User> teacher = userDao.findByCouponCode(coupon.getCouponCode().substring(0, 5));
        if (teacher.isEmpty()) {
            return new Result<>(false, 5005, "Geçersiz kupon kodu!");
        }
        List<ShoppingCart> shoppingCarts = shoppingCartDao.findAllByUsersIdAndStatusAndClassesUserId(studentId, true, teacher.get().getId());
        if (shoppingCarts.isEmpty()) {
            return new Result<>(false, 5005,
                    String.format("Sepetinizde %s öğretmenine ait sınıf bulunamadı!",
                            teacher.get().getNickName()));
        }
        for (ShoppingCart cart : shoppingCarts) {
            if (cart.getCoupons() == null) {
                cart.setCoupons(coupon);
                shoppingCartDao.save(cart);
                return new Result<>(true, 200,
                        String.format("Kupon kodunuz %s sınıfına uygulanmıştır.",
                                cart.getClasses().getClassName()));
            }
        }
        return new Result<>(false, 5005, String.format("Sepetinizde %s öğretmenine ait kupon kodu uygulanabilecek sınıf bulunamadı!",teacher.get().getNickName()));
    }
    private Result<String> rehCouponControl(StudentCoupon coupon,UUID studentId){
        List<ShoppingCart> shoppingCarts = shoppingCartDao.findAllByUsersIdAndStatusAndClassesClassType(studentId, true, ClassType.INDIVIDUAL);
        if(shoppingCarts.isEmpty())
            return new Result<>(false, 5005, "Sepetinizde kupon uygulanacak rehberlik sınıfı bulunamadı!");

        for (ShoppingCart cart : shoppingCarts) {
            if (cart.getCoupons() == null) {
                if (teacherLessonDao.findByUserTeacherIdAndLessonExamLessonId(
                        cart.getClasses().getUser().getId(), 14).isPresent()) {
                    cart.setCoupons(coupon);
                    shoppingCartDao.save(cart);
                    return new Result<>(true, 200, String.format("Kupon kodunuz %s sınıfına uygulanmıştır.", cart.getClasses().getClassName()));
                }
            }
        }
        return new Result<>(false,5005,"Sepetinizde kupon kodu uygulabilecek rehberlik sınıfı bulunamadı!");
    }
    private Result<String> groupCouponControl(StudentCoupon coupon, UUID studentId){
        List<ShoppingCart> shoppingCarts = shoppingCartDao.findAllByUsersIdAndStatusAndClassesClassType(studentId, true, ClassType.GROUP);
        if(shoppingCarts.isEmpty())
            return new Result<>(false, 5005, "Sepetinizde kupon uygulanacak grup sınıf bulunamadı!");
        for (ShoppingCart cart : shoppingCarts) {
            if (cart.getCoupons() == null) {
                cart.setCoupons(coupon);
                shoppingCartDao.save(cart);
                return new Result<>(true, 200, String.format("Kupon kodunuz %s sınıfına uygulanmıştır.", cart.getClasses().getClassName()));
            }
        }
        return new Result<>(false, 5005, "Sepetinizde kupon uygulanacak grup sınıf bulunamadı!");
    }
    private Result<String> individualCouponControl(StudentCoupon coupon, UUID studentId){
        List<ShoppingCart> shoppingCarts = shoppingCartDao.findAllByUsersIdAndStatusAndClassesClassType(studentId, true, ClassType.INDIVIDUAL);
        if(shoppingCarts.isEmpty())
            return new Result<>(false, 5005, "Sepetinizde kupon uygulanacak sınıf bulunamadı!");

        for (ShoppingCart cart : shoppingCarts) {
            if (cart.getCoupons() == null) {
                cart.setCoupons(coupon);
                shoppingCartDao.save(cart);
                return new Result<>(true, 200, String.format("Kupon kodunuz %s sınıfına uygulanmıştır.", cart.getClasses().getClassName()));
            }
        }
        return new Result<>(false, 5005, "Sepetinizde kupon uygulanacak sınıf bulunamadı!");
    }
}
