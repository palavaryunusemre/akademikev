# Akademikev Projesi

## Genel Bakış
Akademikev, Docker kullanılarak Ubuntu sunucusunda dağıtılan Spring Boot tabanlı bir Java uygulamasıdır. Frontend ve backend bileşenlerinden oluşur ve Docker Compose ile düzenlenmiştir. PostgreSQL ve Redis bağımlılıkları bulunur. Uygulama, JWT kimlik doğrulaması, Google ile OAuth2, e-posta bildirimleri ve BigBlueButton ile toplantı entegrasyonu gibi özellikleri destekler.

## Proje Yapısı
- **Backend**: API isteklerini, kimlik doğrulamasını ve veri kalıcılığını yöneten Spring Boot uygulaması.
- **Frontend**: Backend API ile etkileşimde bulunan React tabanlı uygulama.
- **Veritabanı**: İlişkisel veri depolama için PostgreSQL.
- **Önbellek**: Oturum yönetimi ve önbellekleme için Redis.
- **Docker**: Docker Compose ile konteynerleştirilmiş dağıtım.

## Ön Koşullar
- Ubuntu sunucusunda Docker ve Docker Compose kurulu olmalı.
- Backend geliştirme için Java 17.
- Backend derleme için Maven.
- PostgreSQL veritabanı ve Redis örneğine erişim.
- E-posta işlevselliği için SMTP sunucu kimlik bilgileri.
- Kimlik doğrulama için Google OAuth2 kimlik bilgileri.
- Toplantı entegrasyonu için BigBlueButton sunucu URL'si ve gizli anahtarı.

## Kurulum Talimatları

### 1. Depoyu Klonlayın
```bash
git clone https://github.com/palavaryunusemre/akademikev
cd akademikev
```

### 2. Ortam Ayarlarını Yapılandırın
Hassas veriler için `docker-compose.yml` dosyasında veya bir `.env` dosyasında aşağıdaki ortam değişkenlerini ayarlayın:
- Veritabanı kimlik bilgileri (`POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_DB`).
- JWT gizli anahtarı (`JWT_SECRET_KEY`).
- Google OAuth2 istemci kimliği ve gizli anahtarı (`SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_CLIENT-ID`, `SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_CLIENT-SECRET`).
- SMTP sunucu bilgileri (`SPRING_MAIL_HOST`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD`).
- BigBlueButton sunucu URL'si ve gizli anahtarı (`BBB_SERVER_URL`, `BBB_SERVER_SECRET`).
- Ödeme ağ geçidi kimlik bilgileri (`MERCHANT_ID`, `MERCHANT_KEY`, `MERCHANT_SALT`).

### 3. Docker Compose Kurulumu
`docker-compose.yml` dosyası aşağıdaki servisleri tanımlar:
- **frontend**: `yunusemrepalavar/akademikev-front:v1.0.4` görüntüsünden oluşturulan React uygulaması, 8084 portunda çalışır.
- **app**: `yunusemrepalavar/akademikev-backend:v1.0.3` görüntüsünden oluşturulan Spring Boot backend, 8082 portunda çalışır.
- **postgres**: Kalıcı depolamaya sahip PostgreSQL veritabanı.
- **redis**: Önbellekleme için Redis örneği.

Servisleri başlatmak için:
```bash
docker-compose up -d
```

Servisleri durdurmak için:
```bash
docker-compose down
```

### 4. Yerel Olarak Derleme ve Çalıştırma (İsteğe Bağlı)
Projeyi yerel olarak derlemek isterseniz:

#### Backend
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

#### Frontend
```bash
cd frontend
npm install
npm start
```

### 5. Uygulamaya Erişim
- Frontend: `http://localhost:8084`
- Backend API: `https://api.schkoll.com.tr` (yerel olarak `http://localhost:8082`)
- Swagger UI (API dokümantasyonu): `http://localhost:8082/swagger-ui.html`

## Temel Özellikler
- **Kimlik Doğrulama**: JWT tabanlı kimlik doğrulama ve Google OAuth2 desteği.
- **Veritabanı**: JPA/Hibernate ile PostgreSQL kullanımı.
- **Önbellekleme**: Oturum yönetimi ve önbellekleme için Redis.
- **E-posta Bildirimleri**: E-posta gönderimi için SMTP yapılandırması.
- **Toplantı Entegrasyonu**: En fazla 50 katılımcı ve 60 dakika süreli video konferanslar için BigBlueButton.
- **Dosya Yüklemeleri**: Yüklenen görseller için `/var/app/images` dizininde kalıcı depolama.
- **API Dokümantasyonu**: Endpoint dokümantasyonu için OpenAPI/Swagger.

## Bağımlılıklar
Backend, Spring Boot ile geliştirilmiştir ve aşağıdaki temel bağımlılıkları içerir (bkz. `pom.xml`):
- `spring-boot-starter-web`: RESTful API'ler için.
- `spring-boot-starter-data-jpa`: Veritabanı işlemleri için.
- `spring-boot-starter-security`: JWT ve OAuth2 kimlik doğrulaması için.
- `spring-boot-starter-data-redis`: Redis önbellekleme için.
- `spring-boot-starter-mail`: E-posta işlevselliği için.
- `springdoc-openapi-starter-webmvc-ui`: Swagger UI için.
- `postgresql`: PostgreSQL sürücüsü.
- `jjwt`: JWT işlemleri için.
- `lombok`: Boilerplate kodu azaltmak için.

## Docker Yapılandırması
- **Ağlar**: Servis iletişimi için `app-network` (bridge) ve `npm_network` (harici) kullanılır.
- **Birimler (Volumes)**:
  - `postgres_data`: PostgreSQL verileri için kalıcı depolama.
  - `redis_data`: Redis verileri için kalıcı depolama.
  - `images_data`: Yüklenen görseller için kalıcı depolama.
- **Sağlık Kontrolleri**:
  - PostgreSQL: Veritabanı hazır olup olmadığını `pg_isready` ile kontrol eder.
  - Redis: Bağlantıyı `redis-cli ping` ile doğrular.

## Ortam Değişkenleri
Backend (`app` servisi) için önemli ortam değişkenleri:
- `SPRING_DATASOURCE_URL`: PostgreSQL için JDBC URL'si.
- `SPRING_REDIS_HOST`: Redis sunucusu.
- `SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_CLIENT-ID`: Google OAuth2 istemci kimliği.
- `SPRING_MAIL_HOST`: E-posta için SMTP sunucusu.
- `BBB_SERVER_URL`: BigBlueButton sunucu URL'si.
- `APP_UPLOAD_DIR`: Görsel yükleme dizini.

## Sorun Giderme
- **Veritabanı Bağlantı Sorunları**: PostgreSQL'in çalıştığından ve erişilebilir olduğundan emin olun. `SPRING_DATASOURCE_URL`, `POSTGRES_USER` ve `POSTGRES_PASSWORD` değişkenlerini kontrol edin.
- **Redis Bağlantı Sorunları**: Redis'in çalıştığını ve `SPRING_REDIS_HOST` ile `SPRING_REDIS_PORT` değişkenlerinin doğru olduğunu doğrulayın.
- **OAuth2 Hataları**: Google OAuth2 kimlik bilgilerini ve yönlendirme URL'sini kontrol edin.
- **E-posta Sorunları**: SMTP kimlik bilgilerini doğrulayın ve `SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH` ile `SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE` ayarlarının doğru olduğundan emin olun.
- **Docker Sorunları**: Hatalar için `docker-compose logs` komutuyla logları kontrol edin.


## Güncelleme Notları

### v1.0.4
- Eğitmenlerin tanıtım videosu eklenmesi ve düzenlenmesi için `/setVideoUrl` api'si eklendi.
- `/getAllTeacher` ve `/searchTeachers` apilerinin response içerisine `videoUrl` satırı eklendi.
- Öğrenci kurs talebi oluşturduğunda `COURSE_REQUEST_NOTIFY_EMAIL` ortam değişkeninde tanımlı email adresine mail gönderilmektedir.

### v1.0.5
- Toplantı saati güncellenirken toplantı yapılmış ise toplantı süresi sıfırlanmıyordu. Bu düzeltildi.
- Eğitim paketleri için create, get, update api'leri eklendi.
- Eğitim paketleri için sepet işlemleri eklendi.
- Eğitim paketleri için satın alım işlemleri eklendi.
- Ücretsiz eğitim içeri alınırken geçersiz token hatası giderildi.

### v1.0.6
- Ödeme alındıktan sonra ürünün sepette kalması giderildi.

### v1.0.7
- Grafana configleri yapıldı.

### v1.0.8
- Data access katmanlarında gereksiz kullanımlar düzenlendi.

### v1.0.8.1
- Mail configleri değiştirildi.

### v1.0.9
- Eğitim paketi ders içeriği ekleme.
- Eğitim paketi ders içeriklerini gör.
- Eğitim paketi ders içeriğini düzenle.
- Eğitim paketi ders içeriği sil.

### v1.0.10
- Eğitim paketleri için sınıf oluşturma eklendi.
- Sınıf oluşturulurken bir haftalık ders takvimi girilmeli. Geri kalan ders takvimi otomatik oluşturulmaktadır.

### v1.0.10.1
- Eğitim paketleri sınıfların ve sınıf ders programlarının gürüntülenmesi eklendi.

### v1.0.10.2
- Eğitim paketleri sınıf bilgilerini gösterme.
- Sınıf bilgilerini güncelleme.
- Sınıf ders saatinin güncellenmesi.

### v1.0.10.3
- Eğitim paketleri sınıfları için eğitmen ataması ve atanan eğitmenin değiştirilmesi eklendi.
- Eğitim paketleri sınıf bilgileri gösterilirken eğitmen ad soyad bilgisi eklendi.

### v1.0.10.4
- Eğitim paketleri sınıflarına öğrencilerin atanması.
- getEducationPackageClasses methodu parametre alacak şekilde güncellendi.
- getEducationPackageClasses methodu sadece sınıf verileri dönüyor. Sınıfın ders takvimi response içerisinden çıkarıldı.
- getEducationPackageClasses methodu öğrenciler içinde kendi sınıflarının bilgilerini gösterecek şekilde ayarlandı.
- getEducationPackageClasses methodu öğretmenler içinde kendi sınıflarının bilgilerini gösterecek şekilde ayarlandı.
- getLessonTimes methodu ile sınıfların ders takvimlerine erişim sağlanması ayarlandı.

### v.1.0.10.5
- Meeting tablosuna educationPackageLessonTime eklendi.
- Meeting tablosundaki teacherClassTimes alanı nullable ayarlandı.
- Create meeting metodu düzenlendi. Eğitim paketleri içinde toplantı açılabilmesi sağlandı.

### v1.0.10.6
- Öğrenci ve öğretmenlerin aktif toplantılarını görürken, eğitim paketlerine ait toplantılarında görmeleri sağlandı.

### v1.0.10.7
- Eğitim paketleri sınıf oluşturulurken ek kontroller eklendi.

### v1.0.10.8
- getEducationPackageClasses api'sinin response içerisine `studentCount` parametresi eklendi.
- EducationPackageLessonTimeDao içerisinde control sorgusundaki sorun giderildi.

### v1.0.10.9
- TeachersOutput içerisinde id parametresi eklendi.
- Sınıflara öğretmenlerin atanmasında sınava ve derse göre öğretmenleri listelenmesi için GET_TEACHERS api'si eklendi.
- Sınıflara öğrenci atanırken karşılaşılan bir hata düzeltildi.

### v1.0.10.10
- EducationPackageLessonTimeOutput dönüş değerine `teacherId` parametresi eklendi.
- getEducationPackageClasses api'sinin parametresiz tetiklenmesi sağlandı.

### v1.0.10.11
- Toplantı başlatılırken endTime ve duration parametreleri yanlış hesaplanıyordu. Bu sorun giderildi.
- Öğrenci aktif canlı derslerini kontrol ederken öğretmene göre kontrol ediyordu. Bunun yerine artık tüm aboneliklerinde ki canlı derslerini tek seferde kontrol ediyor.
- GetMeetingOutput içerisine `nextLessonTime` parametresi eklendi.

### v1.0.10.12
- Response parametrelerindeki date formatlandı.
- EducationPackageLessonTimeDao içerisindeki control sorgusu optimize edildi.
- Eğitim paketleri için ders saati değiştirildiğinde öğretmen ve öğrencilere email ile bildirim verilmesi sağlandı.
- EducationPackageOutput içerisine `studentCount` parametresi eklendi.
- TeacherClassTimesForCurrentWeekOutput içerisine `educationPackageLessonTimeId` parametresi eklendi.
- getTeacherWeeklyClass api'si parametresiz çalışacak şekilde düzenlendi.
- Öğretmenin ders programının içerisine eğitim paketleride eklendi.

### v1.1.0
- Eğitim paketleri için indirimli fiyat eklendi.

### v1.1.1
- TeachersOutput içerisine `videoUrl` parametresi eklendi.

### v1.1.2
- Sınıf tiplerine göre kupon oluşturalabilmesi sağlandı.
- `setVideoUrl` metodu için cache'ler düzenlendi.

### v1.1.3
- Toplantı kayıtlarına erişim düzenlendi.
- Özel dersler için kayıtlı toplantılara toplu erişim sağlandı.
- Eğitim paketleri kayıtlı eğitimleri için sınıf takvimi üzerinden erişim sağlanacak şekilde düzenlendi.

### v1.1.4
- Çeşitli düzenlemeler yapıldı.

### v1.1.4.1
- entity'lerdeki updateAt değişkeni için düzenlemeler yapıldı.

### v1.1.5
- 5000 hataları için mesaj kısaltıldı. 
- 5000 hatası alınınca `error@akademikev.com` adresine mail atılacak şekilde düzenlendi.
- Öğrenci bir sınıfa abone olunca redis kaynaklı search teacher api yanıtında bir hatalı listeleme oluyordu. Bu hata giderildi.

### v1.1.6
- searchTeacher api yanıtında abone olunabilir sınıf sayıları hatalı idi. Düzeltildi.
- subscription methodu için Transactional yapısı düzenlendi.

### v1.1.7
- Bireysel sınıflar için 1 ders saati sınırlaması kaldırıldı.

### v1.1.8
- Öğretmenler için özel indirim kuponu üretilmesi sağlandı.
- Öğretmenler için kupon anahtarı oluşturulması sağlandı.

### v1.1.9
- `getActiveTeacher` api yanıtına `couponCode` parametresi eklendi.
- Sepette kupon uygulanırken öğretmene ait özel kupon kodu uygulanabilir hale getirildi.

### v1.1.9.1
- Bazı hatalar giderildi.

### v1.1.9.2
- Kupon kontrolleri ile alakalı bazı hatalar düzeltildi.

### v1.2.0
- Öğrencilerin test oluşturabilmeleri için entityler oluşturuldu.

### v1.2.1
- Admin panelinden soru havuzuda alt sınav - ders bazlı soruların eklenebilmesi için `questionPool` api'si eklendi.
- Öğrencileri test oluşturabilmesi için `generateCustomTest` api'si eklendi.

### v1.2.2
- Öğrencilerin oluşturdukları testleri görebilmeleri için `getStudentCustomTests` api'si eklendi.
- Öğrencilerin oluşturdukları testleri sorularını görebilmesi için `getStudentCustomTestQuestions` api'si eklendi.
- Öğrencilerin oluşturdukları testleri çözdükten sonra tamamlamak için `endStudentCustomTest` api'si eklendi.
- Öğrencileri oluşturdukları testlerin sonuçlarıda öğrencinin genel skor verilerine eklendi.
- Öğrenciler test bilgilerini görürken doğru, yanlış ve boş soru sayılarını görebilmektedir. Böylelikle test bazlı doğruluk oranı hesaplanabilmektedir.

### v1.2.3
- Öğrencinin test oluşturma süreci asenkron olarak ayarlandı.
- Öğrenci 5 dakikada 1 test üretebilmektedir.
- Öğrenciye e-mail ile test oluşturulma sonucunda bildirim gönderilmektedir.
- Bir kaç düzeltme yapıldı.

### v1.2.3.1
- Bazı hatalar giderildi.

### v1.2.3.2
- Bazı düzeltmeler yapıldı.