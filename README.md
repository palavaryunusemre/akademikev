# Question World Uygulaması Deploy Bilgileri

## Docker Image
- Repository: yunusemrepalavar/questionworld:v0.1
- Tag: v0.1
- Pull Command: docker pull yunusemrepalavar/questionworld:v0.1

## Uygulama Bilgileri
- Spring Boot Uygulaması
- Uygulama Adı: questionWorld

## Bağımlılıklar

### PostgreSQL Database
- Port: 5432
- Database Adı: QuestionWorld
- Kullanıcı Adı: postgres
- Dialect: PostgreSQL
- DDL Auto: update
- Show SQL: false

### Redis
- Port: 6379

## Environment Variables
| Variable       | Açıklama                     | Değer                                                              |
|----------------|------------------------------|--------------------------------------------------------------------|
| DB_PASSWORD    | PostgreSQL database şifresi  | REDACTED_DB_PASSWORD                                                              |
| JWT_SECRET_KEY | JWT token için secret key    | REDACTED_JWT_SECRET   |

## Resource İhtiyaçları (önerilen)
- Min CPU: 1 core
- Min RAM: 1GB
- Disk: 2GB

## Bağlantı Gereksinimleri
1. PostgreSQL Database:
   - Service connection string: jdbc:postgresql://[HOST]:5432/QuestionWorld
   - Database migration: Hibernate auto-update

2. Redis Cache:
   - Host: [REDIS_HOST]
   - Port: 6379

## Logging
- Default Spring Boot logging yapılandırması
- Log seviyeleri: INFO, ERROR, WARN, DEBUG

## Notlar
- PostgreSQL ve Redis servislerinin uygulama başlamadan önce ayakta olması gerekiyor
- Database schema'sı Hibernate tarafından otomatik oluşturulacak (ddl-auto: update)
- JWT authentication kullanıldığı için secret key'in güvenli bir şekilde saklanması önemli
