# Foyy — Frontend

Spring Boot "foyy" backend'i için hazırlanmış React + TypeScript + Vite arayüzü.
Bu sürüm, backend'e eklenen tüm yeni endpoint'lerle (gerçek login, profil, cüzdan,
portföy, enstrüman listesi, işlem geçmişi, görev listesi, seviye bilgisi) uçtan uca
entegre çalışır.

## Kurulum

**Önce backend'i güncelle:** `foyy-backend-guncel.zip` içindeki dosyaları mevcut
Spring Boot projenin üzerine kopyala (aynı paket yollarını koruyarak), sonra normal
şekilde çalıştır (`mvn spring-boot:run` veya IDE'den). Backend `localhost:8080`'de
ayağa kalkmalı.

```bash
npm install
cp .env.example .env    # gerekirse VITE_API_BASE_URL'i düzenle
npm run dev
```

Frontend `http://localhost:5173` üzerinde açılır.

## Uçtan uca akış

1. **Kayıt ol** → `POST /api/users/register` (10.000 ₺ ile başlayan cüzdan otomatik açılır)
2. **Giriş yap** → `POST /api/users/login` (e-posta/şifre gerçekten doğrulanır)
3. **Panel** → profil (`GET /api/users/{id}`), cüzdan (`GET /api/wallets/{userId}`),
   portföy (`GET /api/portfolio/{userId}`) ve seviye (`GET /api/levels`) canlı çekilir
4. **Al/Sat** → enstrüman listesi (`GET /api/instruments`) dropdown'dan seçilir,
   `POST /trade/buy` veya `/trade/sell` ile işlem yapılır
5. **Görevler** → tüm görevler (`GET /api/challenges`) ve kullanıcının durumu
   (`GET /api/challenges/mine`) birlikte gösterilir; kabul et / tamamla anlık güncellenir
6. **İşlemler** → `GET /api/transactions/{userId}` ile geçmiş listelenir
7. **Piyasa** → `POST /api/market/update-prices` ile BIST 100 fiyatları manuel çekilebilir

## Backend'de yapılan tüm değişiklikler (özet)

`foyy-backend-guncel.zip` şu değişiklikleri içerir:

- **CORS + güvenlik**: `SecurityConfig` artık aktif (önceden tamamen yorum satırıydı —
  bu da `spring-boot-starter-security` bağımlılığı yüzünden TÜM endpoint'lerin
  varsayılan Basic Auth ile kilitli olduğu anlamına geliyordu). Artık CORS açık ve
  şifreler `BCryptPasswordEncoder` ile hash'leniyor.
- **Gerçek login**: `POST /api/users/login` — e-posta/şifre doğrular, `LoginResponse`
  döner. **JWT üretmiyor** (bkz. aşağıdaki "kalan sınırlamalar").
- **Yeni GET endpoint'leri**:
  - `GET /api/users/{id}` — profil, XP, seviye
  - `GET /api/wallets/{userId}?currency=TRY` — bakiye
  - `GET /api/instruments`, `GET /api/instruments/{id}` — enstrüman listesi/detayı
  - `GET /api/portfolio/{userId}` — sahip olunan enstrümanlar
  - `GET /api/transactions/{userId}` — işlem geçmişi
  - `GET /api/challenges` — tüm görevler
  - `GET /api/challenges/mine?userId=` — kullanıcının görev durumları
  - `GET /api/levels` — seviye adları ve gereken XP eşikleri
- **Daha önce boş olan dosyalar dolduruldu**: `WalletController`,
  `MarketDataService` (artık gerçek bir arayüz ve `MarketDataServiceImpl` onu
  implement ediyor).
- **Kapsamlı exception sistemi**: `ResourceNotFoundException` (404),
  `InvalidCredentialsException` (401), `DuplicateResourceException` (409),
  `InvalidRequestException` / `InsufficientBalanceException` /
  `InsufficientQuantityException` (400). Hepsi `GlobalExceptionHandler` üzerinden
  tutarlı `{"message": "..."}` JSON'ı ve doğru HTTP status koduyla dönüyor.
  Önceden `InsufficientBalanceException` düz `RuntimeException`'dan miras alıyordu
  ve mesajı hiç kullanıcıya ulaşmıyordu (genel 500 handler'a düşüyordu) — bu düzeltildi.
- Controller'lardaki gereksiz try/catch blokları temizlendi; hata yönetimi merkezi.

## Kalan sınırlamalar (bilerek bırakıldı, README'de şeffaf tutuyorum)

- **JWT yok.** `/api/users/login` kimliği doğruluyor ama bir token üretmiyor.
  Frontend, girişten sonra `userId`'yi tarayıcıda tutup sonraki her istekte
  parametre olarak gönderiyor. Bu, herhangi birinin `userId`'yi değiştirip başka
  bir kullanıcı adına işlem yapabileceği anlamına gelir. Prod'a çıkmadan önce:
  - Login'de bir JWT üretilmeli (`io.jsonwebtoken` veya benzeri bir kütüphaneyle)
  - `SecurityConfig`'teki `.anyRequest().permitAll()` kaldırılıp korunması gereken
    endpoint'ler `.authenticated()` yapılmalı
  - `userId`'nin `@RequestParam`/body yerine `SecurityContextHolder`'daki
    `Authentication`'dan okunması gerekir (`ChallengeController`, `TradeController`
    içindeki ilgili TODO yorumları zaten bunu işaret ediyor)
- **`POST /api/market/update-prices` hâlâ herkese açık.** Gerçek ortamda admin
  rolüne veya iç bir zamanlayıcıya kısıtlanmalı.
- **API anahtarı hâlâ `application.properties` içinde düz metin.** Ortam
  değişkenine taşınması önerilir.
- **CORS origin'i hardcoded** (`http://localhost:5173`). Prod domain'i eklenmeli.

## Klasör yapısı

```
src/
  api/          axios client + tüm endpoint çağrıları (foyyApi.ts)
  types/        backend DTO/enum karşılıkları
  context/      localStorage tabanlı oturum (SessionContext)
  components/   Layout, Alert, RequireSession
  pages/        Register, Login, Dashboard, Trade, Challenges, Transactions, MarketAdmin
```
