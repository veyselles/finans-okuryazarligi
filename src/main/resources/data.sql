-- ============================================================
-- FOYY — Örnek Veri Seti (Quiz + Challenge)
-- Bu script her uygulama başlangıcında (spring.sql.init.mode=always)
-- çalışır. Tüm INSERT'ler açık PK (ID) + "ON DUPLICATE KEY UPDATE"
-- ile idempotent'tir: script kaç kez çalışırsa çalışsın veri
-- ÇOĞALMAZ, sadece güncellenir. Kullanıcı ilerlemesi (USER_QUIZ_RESULTS,
-- USER_CHALLENGES, WALLET, vb.) bu script tarafından ASLA silinmez.
-- ============================================================

-- ------------------------------------------------------------
-- 1) QUIZZES (5 kategori)
-- ------------------------------------------------------------
INSERT INTO quizzes (QUIZ_ID, TITLE, CATEGORY, REWARD_BALANCE, REWARD_SCORE, REWARD_XP, DESCRIPTION, IS_ACTIVE)
VALUES
(1, 'Emtia Bilgisi', 'Emtia', 25.00, 100, 50, 'Altin ve gumus piyasalarinin temel dinamiklerini test et.', 1),
(2, 'Doviz Piyasalari', 'Doviz', 25.00, 100, 50, 'Kur, parite ve doviz riskleri hakkinda bilgini olc.', 1),
(3, 'Borsa ve Hisse Senetleri', 'Borsa', 35.00, 120, 70, 'BIST, temettu ve hisse senedi kavramlarina hakim misin?', 1),
(4, 'Yatirim Stratejileri', 'Yatirim', 35.00, 120, 70, 'Risk yonetimi, cesitlendirme ve portfoy stratejileri.', 1),
(5, 'Ekonomi 101', 'Finans', 25.00, 100, 50, 'Enflasyon, faiz ve temel makroekonomi kavramlari.', 1)
ON DUPLICATE KEY UPDATE
  TITLE = VALUES(TITLE),
  CATEGORY = VALUES(CATEGORY),
  REWARD_BALANCE = VALUES(REWARD_BALANCE),
  REWARD_SCORE = VALUES(REWARD_SCORE),
  REWARD_XP = VALUES(REWARD_XP),
  DESCRIPTION = VALUES(DESCRIPTION),
  IS_ACTIVE = VALUES(IS_ACTIVE);

-- ------------------------------------------------------------
-- 2) QUIZ 1 — EMTİA BİLGİSİ (Altın ve Gümüş)
-- ------------------------------------------------------------
INSERT INTO quiz_questions (QUESTION_ID, QUIZ_ID, QUESTION_TEXT, DESCRIPTION, OPTION_0, OPTION_1, OPTION_2, OPTION_3, CORRECT_OPTION)
VALUES
(101, 1, 'Altin fiyati uluslararasi piyasalarda hangi para birimi cinsinden islem gorur?', '', 'Euro', 'Dolar (USD)', 'Sterlin', 'Japon Yeni', 1),
(102, 1, 'Ons birimi kac grama esittir?', '', 'Yaklasik 10 gram', 'Yaklasik 100 gram', 'Yaklasik 31.1 gram', 'Yaklasik 50 gram', 2),
(103, 1, 'Altin neden guvenli liman olarak kabul edilir?', '', 'Yuksek faiz getirisi oldugu icin', 'Her zaman yukseldigi icin', 'Ekonomik belirsizlikte degerini korudugu icin', 'Devlet garantisi oldugu icin', 2),
(104, 1, 'Gumusnun altina kiyasla fiyat oynakligi nasildir?', '', 'Daha dusuktur', 'Tamamen aynidir', 'Daha yuksektir', 'Hic oynakligi yoktur', 2),
(105, 1, 'Altin fiyatini en cok etkileyen faktor hangisidir?', '', 'Hava kosullari', 'ABD Dolari degeri ve enflasyon beklentileri', 'BIST endeksi', 'Turkiye faiz orani', 1),
(106, 1, 'XAU sembolu neyi temsil eder?', '', 'Gumus', 'Altin', 'Euro', 'Bakir', 1),
(107, 1, 'Gumus hangi sektorde endustriyel kullanim alani bulur?', '', 'Tarim', 'Insaat', 'Elektronik ve gunes enerjisi', 'Tekstil', 2),
(108, 1, 'Altin fiyati ile ABD Dolari arasindaki iliski genellikle nasildir?', '', 'Dogru orantilidir', 'Ters orantilidir', 'Iliskisi yoktur', 'Her zaman ayni yonde hareket eder', 1),
(109, 1, 'Gram altin fiyati nasil hesaplanir?', '', 'Ons fiyati x 31.1', 'Ons fiyati / 31.1', 'Ons fiyati + 31.1', 'Ons fiyati - 31.1', 1),
(110, 1, 'Altin standardi nedir?', '', 'Altinin gram fiyatini belirleyen sistem', 'Para biriminin degerinin altina baglandigi eski sistem', 'Altin kalite sertifikasi', 'Merkez bankasi altin rezervi', 1),
(111, 1, 'Hangi kuresel gelisme altin fiyatini artirir?', '', 'Kuresel ekonomik buyume', 'Savas ve siyasi kriz donemleri', 'Faiz oranlarinin dusmesi', 'Hem B hem C', 3),
(112, 1, 'XAG sembolu neyi temsil eder?', '', 'Altin', 'Gumus', 'Bakir', 'Platin', 1)
ON DUPLICATE KEY UPDATE
  QUIZ_ID = VALUES(QUIZ_ID), QUESTION_TEXT = VALUES(QUESTION_TEXT), DESCRIPTION = VALUES(DESCRIPTION),
  OPTION_0 = VALUES(OPTION_0), OPTION_1 = VALUES(OPTION_1), OPTION_2 = VALUES(OPTION_2), OPTION_3 = VALUES(OPTION_3),
  CORRECT_OPTION = VALUES(CORRECT_OPTION);

-- ------------------------------------------------------------
-- 3) QUIZ 2 — DÖVİZ PİYASALARI (Döviz ve Kur)
-- ------------------------------------------------------------
INSERT INTO quiz_questions (QUESTION_ID, QUIZ_ID, QUESTION_TEXT, DESCRIPTION, OPTION_0, OPTION_1, OPTION_2, OPTION_3, CORRECT_OPTION)
VALUES
(201, 2, 'Doviz kuru nedir?', '', 'Bir ulkenin faiz orani', 'Bir para biriminin baska bir para birimi cinsinden degeri', 'Enflasyon orani', 'Merkez bankasi rezervi', 1),
(202, 2, 'USD/TRY paritesi 33.00 ise ne anlama gelir?', '', '1 TL = 33 Dolar', '1 Dolar = 33 TL', '33 Dolar = 1 TL', 'Dolar deger kaybetti', 1),
(203, 2, 'Doviz piyasasi (Forex) haftanin kac gunu islem gorur?', '', 'Sadece is gunleri 10:00-18:00', 'Haftanin 5 gunu 24 saat', '7 gun 24 saat', 'Ayda iki kez', 1),
(204, 2, 'Enflasyon bir para biriminin degerini nasil etkiler?', '', 'Degerini artirir', 'Hicbir etkisi yoktur', 'Degerini dusurur', 'Sabit tutar', 2),
(205, 2, 'EUR/USD paritesinde baz para birimi hangisidir?', '', 'USD', 'EUR', 'Ikisi de esit', 'Hicbiri', 1),
(206, 2, 'Kur riskinden korunmak icin ne yapilabilir?', '', 'Tum parayi tek dovize yatirmak', 'Farkli para birimlerine cesitlendirmek', 'Sadece TL tutmak', 'Hicbir sey yapilmaz', 1),
(207, 2, 'Merkez bankasi faizi artirirsa doviz kuruna etkisi ne olur?', '', 'Doviz yukselir', 'Etkisi olmaz', 'Genellikle yerel para deger kazanir', 'Doviz duser', 2),
(208, 2, 'Cari acik nedir?', '', 'Devletin butce acigi', 'Bir ulkenin ithalatinin ihracatindan fazla olmasi', 'Merkez bankasinin zarari', 'Enflasyon ile faiz farki', 1),
(209, 2, 'Hangi ulkenin para birimi rezerv para olarak kabul edilir?', '', 'Japonya - Yen', 'Almanya - Euro', 'ABD - Dolar', 'Ingiltere - Sterlin', 2),
(210, 2, 'Doviz alirken spread ne anlama gelir?', '', 'Komisyon indirimi', 'Alis ve satis kuru arasindaki fark', 'Doviz transfer ucreti', 'Vergi orani', 1),
(211, 2, 'Turkiye de doviz alim satimi hangi kurum tarafindan denetlenir?', '', 'Hazine', 'BDDK', 'TCMB', 'SPK', 2),
(212, 2, 'Carry trade nedir?', '', 'Doviz saklama yontemi', 'Dusuk faizli ulkeden borclanip yuksek faizli ulkeye yatirim yapma', 'Doviz bozdurmak', 'Capraz kur hesabi', 1)
ON DUPLICATE KEY UPDATE
  QUIZ_ID = VALUES(QUIZ_ID), QUESTION_TEXT = VALUES(QUESTION_TEXT), DESCRIPTION = VALUES(DESCRIPTION),
  OPTION_0 = VALUES(OPTION_0), OPTION_1 = VALUES(OPTION_1), OPTION_2 = VALUES(OPTION_2), OPTION_3 = VALUES(OPTION_3),
  CORRECT_OPTION = VALUES(CORRECT_OPTION);

-- ------------------------------------------------------------
-- 4) QUIZ 3 — BORSA VE HİSSE SENETLERİ (Hisse Senedi ve BIST)
-- ------------------------------------------------------------
INSERT INTO quiz_questions (QUESTION_ID, QUIZ_ID, QUESTION_TEXT, DESCRIPTION, OPTION_0, OPTION_1, OPTION_2, OPTION_3, CORRECT_OPTION)
VALUES
(301, 3, 'Hisse senedi nedir?', '', 'Sirkete borc verme belgesi', 'Bir sirkete ortak olmayi saglayan menkul kiymet', 'Devlet tahvili', 'Doviz alim belgesi', 1),
(302, 3, 'BIST100 endeksi neyi gosterir?', '', 'Turkiye nin en buyuk 100 sirketinin hisselerinden olusan endeksi', '100 farkli doviz paritesini', 'Turk merkez bankasi rezervlerini', 'En ucuz 100 hisseyi', 0),
(303, 3, 'Temettu nedir?', '', 'Hisse fiyatindaki gunluk artis', 'Sirketin karindan hissedarlara dagittigi pay', 'Borsa komisyonu', 'Hisse bolunmesi', 1),
(304, 3, 'Piyasa degeri nasil hesaplanir?', '', 'Hisse fiyati + Temettu', 'Hisse fiyati x Toplam hisse adedi', 'Toplam varliklar - Borclar', 'Yillik gelir / Hisse adedi', 1),
(305, 3, 'Boga piyasasi ne demektir?', '', 'Fiyatlarin dustugu piyasa', 'Fiyatlarin yukseldigi piyasa', 'Islem hacminin dusuk oldugu piyasa', 'Sadece emtia piyasasi', 1),
(306, 3, 'Ayi piyasasi hangi durumu ifade eder?', '', 'Yukselen fiyatlar', 'Yatay seyreden piyasa', 'Yuzde 20 veya daha fazla dusen piyasa', 'Hacim artisi', 2),
(307, 3, 'Lot nedir?', '', 'Hisse senedi fiyat birimi', 'Borsada alinip satilabilen en kucuk hisse adedi birimi', 'Komisyon miktari', 'Temettu odemesi', 1),
(308, 3, 'F/K orani (Fiyat/Kazanc) ne anlama gelir?', '', 'Sirketin toplam borcu', 'Hisse fiyatinin hisse basina kara orani', 'Yillik temettu orani', 'Sirketin buyume hizi', 1),
(309, 3, 'ASELSAN hangi sektorde faaliyet gosterir?', '', 'Gida', 'Savunma ve elektronik', 'Enerji', 'Tekstil', 1),
(310, 3, 'Endeks nedir?', '', 'Tek bir sirketin hisse fiyati', 'Belirli hisselerin agirlikli ortalamasindan olusan gosterge', 'Merkez bankasi faizi', 'Borsa komisyon orani', 1),
(311, 3, 'Hisse senedi fiyatini dogrudan etkileyen faktor hangisidir?', '', 'Sirketin logosu', 'Arz ve talep ile sirketin finansal performansi', 'Sadece ekonomi haberleri', 'Merkez bankasi kararlari', 1),
(312, 3, 'Halka arz (IPO) nedir?', '', 'Sirketin iflas etmesi', 'Bir sirketin hisselerini ilk kez halka satmasi', 'Hisse geri alimi', 'Temettu dagitimi', 1)
ON DUPLICATE KEY UPDATE
  QUIZ_ID = VALUES(QUIZ_ID), QUESTION_TEXT = VALUES(QUESTION_TEXT), DESCRIPTION = VALUES(DESCRIPTION),
  OPTION_0 = VALUES(OPTION_0), OPTION_1 = VALUES(OPTION_1), OPTION_2 = VALUES(OPTION_2), OPTION_3 = VALUES(OPTION_3),
  CORRECT_OPTION = VALUES(CORRECT_OPTION);

-- ------------------------------------------------------------
-- 5) QUIZ 4 — YATIRIM STRATEJİLERİ (Risk ve Portföy Yönetimi)
-- ------------------------------------------------------------
INSERT INTO quiz_questions (QUESTION_ID, QUIZ_ID, QUESTION_TEXT, DESCRIPTION, OPTION_0, OPTION_1, OPTION_2, OPTION_3, CORRECT_OPTION)
VALUES
(401, 4, 'Portfoy cesitlendirmesi neden yapilir?', '', 'Daha fazla kar elde etmek icin', 'Riski farkli varliklara dagitmak icin', 'Vergi avantaji icin', 'Islem maliyetini dusurmek icin', 1),
(402, 4, 'Limit emir nedir?', '', 'Anlik piyasa fiyatindan alim/satim emri', 'Belirli bir fiyat seviyesine ulasinca gerceklesen emir', 'Iptal edilemeyen emir', 'Sadece satis icin kullanilan emir', 1),
(403, 4, 'Stop-loss emrinin amaci nedir?', '', 'Kar almak', ' Zarari belirli bir seviyede durdurmak', 'Hisse bolmek', 'Temettu almak', 1),
(404, 4, 'Spread nedir?', '', 'Hisse fiyatindaki gunluk degisim', 'Alis ve satis fiyati arasindaki fark', 'Borsa komisyon orani', 'Enflasyon farki', 1),
(405, 4, 'Likidite ne anlama gelir?', '', 'Bir varligin hizlica nakde cevrilabilme kolayligi', 'Bir sirketin toplam borcu', 'Hisse senedinin fiyati', 'Yillik kar orani', 0),
(406, 4, 'Volatilite nedir?', '', 'Hisse senedi fiyatinin kendisi', 'Piyasadaki fiyat oynakligi ve dalgalanma duzeyi', 'Borsa islem hacmi', 'Temettu orani', 1),
(407, 4, 'Ortalama maliyet neden önemlidir?', '', 'Vergiden kacinmak icin', 'Kar/zarar hesaplamak icin gercek alim maliyetini gosterir', 'Hisse adedini artirmak icin', 'Temettu hesaplamak icin', 1),
(408, 4, 'Getiri orani nasil hesaplanir?', '', '(Guncel deger + Baslangic degeri) / 100', '(Guncel deger - Baslangic degeri) / Baslangic degeri x 100', 'Guncel deger / 100', 'Baslangic degeri - Guncel deger', 1),
(409, 4, 'Kisa vadeli yatirim ile uzun vadeli yatirim arasindaki fark nedir?', '', 'Uzun vade her zaman daha risklidir', 'Kisa vade daha dusuk risk tasir', 'Uzun vade piyasa dalgalanmalarini daha iyi absorbe eder', 'Fark yoktur', 2),
(410, 4, 'Asagidakilerden hangisi dusuk riskli yatirim aracidir?', '', 'Kucuk sirket hisseleri', 'Devlet tahvili', 'Kripto para', 'Kaldiracli islemler', 1),
(411, 4, 'Yatirim yapmadan once en onemli adim nedir?', '', 'Hemen alim yapmak', 'Risk toleransini ve hedefleri belirlemek', 'Arkadaslara sormak', 'En yuksek getirili urunu secmek', 1),
(412, 4, 'Portfoy dengelemesi (rebalancing) ne demektir?', '', 'Tum yatirimlari satmak', 'Portfoyu baslangictaki hedef dagilimina geri dondurmek', 'Yeni hisse almak', 'Kar realizasyonu yapmak', 1)
ON DUPLICATE KEY UPDATE
  QUIZ_ID = VALUES(QUIZ_ID), QUESTION_TEXT = VALUES(QUESTION_TEXT), DESCRIPTION = VALUES(DESCRIPTION),
  OPTION_0 = VALUES(OPTION_0), OPTION_1 = VALUES(OPTION_1), OPTION_2 = VALUES(OPTION_2), OPTION_3 = VALUES(OPTION_3),
  CORRECT_OPTION = VALUES(CORRECT_OPTION);

-- ------------------------------------------------------------
-- 6) QUIZ 5 — EKONOMİ 101 (Temel Ekonomi Kavramları)
-- ------------------------------------------------------------
INSERT INTO quiz_questions (QUESTION_ID, QUIZ_ID, QUESTION_TEXT, DESCRIPTION, OPTION_0, OPTION_1, OPTION_2, OPTION_3, CORRECT_OPTION)
VALUES
(501, 5, 'Enflasyon nedir?', '', 'Fiyatlarin genel olarak dusmesi', 'Para biriminin guclenmesi', 'Fiyatlarin genel olarak yukselmesi', 'Faiz oraninin artmasi', 2),
(502, 5, 'Merkez bankasinin temel gorevi nedir?', '', 'Hisse senedi piyasasini yonetmek', 'Para politikasini belirlemek ve fiyat istikrarini saglamak', 'Sirketlere kredi vermek', 'Butce acigini kapatmak', 1),
(503, 5, 'Faiz orani artarsa genel olarak ne olur?', '', 'Borclanma ucuzlar', 'Enflasyon artar', 'Borclanma maliyeti artar, para deger kazanir', 'Hisse senetleri yukselir', 2),
(504, 5, 'GSYIH neyi olcer?', '', 'Bir ulkenin toplam borc miktarini', 'Bir ulkede uretilen toplam mal ve hizmetlerin degerini', 'Merkez bankasi rezervlerini', 'Enflasyon oranini', 1),
(505, 5, 'Deflasyon nedir?', '', 'Para biriminin deger kaybetmesi', 'Fiyatlarin genel olarak dusmesi', 'Issizlik oraninin artmasi', 'Faizlerin yukselmesi', 1),
(506, 5, 'Bilesik faiz ne demektir?', '', 'Her yil sabit faiz almak', 'Faizin ana paraya eklenerek uzerine de faiz islemesi', 'Yalnizca anapara uzerinden faiz hesaplamak', 'Vergi sonrasi faiz orani', 1),
(507, 5, 'Firsat maliyeti nedir?', '', 'Islem komisyonu', 'Bir secimi yaparak vazgecilen en iyi alternatifin degeri', 'Borsa vergisi', 'Enflasyonun maliyeti', 1),
(508, 5, 'Reel faiz nasil hesaplanir?', '', 'Nominal faiz + Enflasyon', 'Nominal faiz - Enflasyon', 'Enflasyon / Nominal faiz', 'Nominal faiz x Enflasyon', 1),
(509, 5, 'Arz nedir?', '', 'Tuketicilerin bir urune olan talebi', 'Ureticilerin belirli bir fiyattan satmak istedigi miktar', 'Piyasadaki toplam para miktari', 'Devlet harcamalari', 1),
(510, 5, 'Bir ulkede issizlik artarsa ekonomiye etkisi genellikle ne olur?', '', 'Tuketim artar, ekonomi buyur', 'Tuketim duser, ekonomi yavaslar', 'Enflasyon yukselir', 'Borsa yukselir', 1),
(511, 5, 'Stagflasyon nedir?', '', 'Hizli ekonomik buyume donemi', 'Yuksek enflasyon ve durgun ekonominin ayni anda yasanmasi', 'Deflasyon ile buyumenin birlesimi', 'Faizlerin sifir oldugu donem', 1),
(512, 5, 'Merkez bankasi para arzini artirirsa ne olur?', '', 'Enflasyon duser', 'Para deger kazanir', 'Enflasyon artabilir, para deger kaybedebilir', 'Faizler yukselir', 2)
ON DUPLICATE KEY UPDATE
  QUIZ_ID = VALUES(QUIZ_ID), QUESTION_TEXT = VALUES(QUESTION_TEXT), DESCRIPTION = VALUES(DESCRIPTION),
  OPTION_0 = VALUES(OPTION_0), OPTION_1 = VALUES(OPTION_1), OPTION_2 = VALUES(OPTION_2), OPTION_3 = VALUES(OPTION_3),
  CORRECT_OPTION = VALUES(CORRECT_OPTION);

-- ------------------------------------------------------------
-- 7) CHALLENGES
-- ------------------------------------------------------------
DELETE FROM user_challenges WHERE CHALLENGE_ID <> 1;
DELETE FROM challenges WHERE CHALLENGE_ID <> 1;

INSERT INTO challenges (CHALLENGE_ID, TITLE, DESCRIPTION, DIFFICULTY, REWARD_AMOUNT, REWARD_XP, CREATOR_ID, START_AT, END_AT, IS_FINALIZED, CRITERIA_TYPE, TARGET_VALUE)
VALUES
(1, 'Ilk Yatirimini Yap', 'Herhangi bir enstrumandan en az 1 adet satin alarak yatirimci yolculuguna basla.', 'EASY', 50.00, 40, NULL, NOW(), DATE_ADD(NOW(), INTERVAL 3650 DAY), 0, 'FIRST_PURCHASE', 1)
ON DUPLICATE KEY UPDATE
  TITLE = VALUES(TITLE),
  DESCRIPTION = VALUES(DESCRIPTION),
  DIFFICULTY = VALUES(DIFFICULTY),
  REWARD_AMOUNT = VALUES(REWARD_AMOUNT),
  REWARD_XP = VALUES(REWARD_XP),
  START_AT = VALUES(START_AT),
  END_AT = VALUES(END_AT),
  CRITERIA_TYPE = VALUES(CRITERIA_TYPE),
  TARGET_VALUE = VALUES(TARGET_VALUE);