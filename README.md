# 📈 Finansal Okuryazarlık ve Trade Simülasyon Uygulaması (FOY)

Bu proje; kullanıcıların finansal okuryazarlık düzeylerini artırmak, canlı/simüle piyasa verileri ile risk almadan yatırım deneyimi kazanmalarını sağlamak ve portföy yönetimini öğretmek amacıyla geliştirilmiş tam kapsamlı (Full-Stack) bir web uygulamasıdır.

---

## 🚀 Proje Mimarisi ve Teknoloji Yığını

Proje, modern yazılım mimarisi prensiplerine ve katmanlı mimariye (Layered Architecture) uygun olarak geliştirilmiştir.

### 🛠️ Backend (Arka Plan)
- **Dil / Framework:** Java 17+, Spring Boot 3.x
- **Güvenlik (Security):** Spring Security, JWT (JSON Web Token) ile Stateless Kimlik Doğrulama
- **Veritabanı (Database):** MySQL (Aiven Cloud Managed DB), Spring Data JPA / Hibernate
- **İletişim & Yapılandırma:** RESTful API, Lombok, Feign Client, WebSocket (Canlı piyasa verileri için)
- **Mimari Yapı:** Service-Repository Pattern, Global Exception Handling, DTO Pattern

### 💻 Frontend (Ön Yüz)
- **Framework / Kütüphane:** React, TypeScript
- **Derleyici & Build Tool:** Vite
- **Stil & Arayüz:** Modern CSS / Responsive Design

---

## 🔑 Öne Çıkan Özellikler

1. **Güvenli Kimlik Doğrulama & Yetkilendirme (JWT):**
   - Merkezi `SecurityConfig` ve `JwtAuthenticationFilter` mimarisi ile korunan güvenli REST endpoint'leri.
   - Kullanıcı kayıt (`/register`), giriş (`/login`) ve rol bazlı erişim yönetimi.

2. **Canlı Piyasa Verisi ve Alım/Satım Simülasyonu (Trade Module):**
   - Anlık enstrüman/hisse senedi takibi ve grafik verileri.
   - Piyasa fiyatından (Market Order) veya Belirli Fiyattan (Limit Order) alım-satım işlemleri.

3. **Portföy ve Cüzdan Yönetimi (Wallet & Portfolio):**
   - Kullanıcı bakiye takibi, varlık dağılımı ve portföy kâr/zarar analizleri.
   - Geçmiş işlem dökümü ve sıralı işlem geçmişi (`Transaction History`).

4. **Finansal Okuryazarlık Testleri ve Görevler (Quiz & Challenge):**
   - Kullanıcıların finansal bilgilerini sınayan etkileşimli Modüller ve Seviye (`Level`) sistemi.
   - Bildirimler ve seviye atlama ödül mekanizmaları.

---

## 🛠️ Kurulum ve Çalıştırma

### 1. Gereksinimler
- Java JDK 17 veya üzeri
- Node.js (v18+) ve npm
- Maven 3.x

### 2. Backend'i Başlatma (Spring Boot)
Proje kök dizininde terminali açın ve aşağıdaki komutları çalıştırın:

```bash
# Bağımlılıkları yükleyin ve uygulamayı derleyin
mvn clean install

# Uygulamayı ayağa kaldırın
mvn spring-boot:run
