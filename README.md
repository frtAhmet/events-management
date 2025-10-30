# Events Management Project

** Proje Adı:** Etkinlik Yönetim Sistemi

** Proje Hakkında:**
Bu proje, etkinlik yönetimi için geliştirilmiş bir Spring Boot uygulamasıdır.
Kullanıcılar, etkinlikler ve sanatçıların yönetimini sağlar. CRUD işlemleri 
ve temel iş mantığı servisler üzerinden gerçekleştirilir.
Projede ayrıca unit testler ile servislerin doğruluğu kontrol edilir.

## Kullanılan Teknolojiler ve Bağımlılıklar

** Java 21**
** Spring Boot 3.5.7**
** Spring Data JPA** (Veritabanı işlemleri için)
** Flyway** (Veritabanı migration için)
** MySQL** (Geliştirme ve üretim ortamları için)
**Lombok** (Getter, Setter, Builder ve Constructor otomasyonu)
** JUnit 5** (Unit testler için)
** Mockito** (Mocking işlemleri ve service testleri için)
**SLF4J ve Logback** (Logging için)

## Veritabanı ve Flyway Migrations
Proje, MySQL veritabanı kullanır ve Flyway ile veritabanı şeması yönetilir.
`src/main/resources/db/migration` dizininde bulunan SQL dosyası, veritabanı
şemasını oluşturmak için kullanılır.

- **users**  
  | Kolon      | Tipi          | Açıklama                    |
  |------------|---------------|-----------------------------|
  | id         | BIGINT        | Primary Key, auto increment |
  | username   | VARCHAR(255)  | Unique, not null            |
  | password   | VARCHAR(255)  | Not null                    |
  | full_name  | VARCHAR(255)  | Not null                    |
  | created_at | TIMESTAMP     | Oluşturulma zamanı          |
  | updated_at | TIMESTAMP     | Güncellenme zamanı          |

- **performers**  
  | Kolon       | Tipi          | Açıklama                   |
  |------------|---------------|-----------------------------|
  | id         | BIGINT        | Primary Key, auto increment |
  | name       | VARCHAR(255)  | Performer adı, not null     |
  | created_at | TIMESTAMP     | Oluşturulma zamanı          |
  | updated_at | TIMESTAMP     | Güncellenme zamanı          |

- **events**  
  | Kolon         | Tipi          | Açıklama                    |
  |---------------|---------------|-----------------------------|
  | id            | BIGINT        | Primary Key, auto increment |
  | name          | VARCHAR(255)  | Etkinlik adı, not null      |
  | summary       | TEXT          | Etkinlik özeti              |
  | description   | TEXT          | Detaylı açıklama            |
  | event_type    | VARCHAR(50)   | Etkinlik tipi (enum)        |
  | start_datetime| TIMESTAMP     | Başlangıç zamanı            |
  | end_datetime  | TIMESTAMP     | Bitiş zamanı                |
  | created_by_id | BIGINT        | User tablosuna FK           |
  | updated_by_id | BIGINT        | User tablosuna FK           |
  | created_at    | TIMESTAMP     | Oluşturulma zamanı          |
  | updated_at    | TIMESTAMP     | Güncellenme zamanı          |

- **event_performers** (many-to-many ilişkisi)  
  | Kolon       | Tipi  | Açıklama                   |
  |------------|-------|-----------------------------|
  | event_id   | BIGINT| Events tablosuna FK         |
  | performer_id| BIGINT| Performers tablosuna FK    |

## Proje Özellikleri

- Kullanıcı yönetimi (Oluşturma, güncelleme, silme ve listeleme)
- Etkinlik yönetimi (Oluşturma, güncelleme, silme ve listeleme)
- Sanatçı yönetimi (Oluşturma, güncelleme, silme ve listeleme)
- Unit testler ile servislerin doğruluğunun kontrolü
- Flyway ile veritabanı şema yönetimi

