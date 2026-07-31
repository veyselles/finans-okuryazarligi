import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useSession } from "@/context/SessionContext";
import { getInstruments } from "@/api/foyyApi";
import type { InstrumentResponse } from "@/types";
import MarketTicker from "@/components/MarketTicker";

export default function HomePage() {
  const { isAuthenticated, session } = useSession();
  const [featuredStocks, setFeaturedStocks] = useState<InstrumentResponse[]>([]);

  useEffect(() => {
    getInstruments()
      .then((data) => setFeaturedStocks(data.slice(0, 6)))
      .catch((err) => console.error("Ana sayfa hisse verileri çekilemedi:", err));
  }, []);

  const currencyFormatter = new Intl.NumberFormat("tr-TR", {
    style: "currency",
    currency: "TRY",
  });

  const performanceFormatter = new Intl.NumberFormat("tr-TR", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });

  return (
    <div>
      <MarketTicker />

      <div style={{ padding: "2rem 1rem", maxWidth: "1200px", margin: "0 auto" }}>
        {/* Hero Bölümü */}
        <div style={{ textAlign: "center", marginBottom: "3.5rem", marginTop: "2rem" }}>
          <span className="page-eyebrow">FOYY — Dijital Borsa Çalışma Alanı</span>
          <h1 style={{ fontSize: "3.3rem", marginBottom: "1rem", color: "var(--text-primary)" }}>
            Borsayı öğren, portföyü yönet, sosyal olarak ilerle.
          </h1>
          <p style={{ fontSize: "1.05rem", color: "var(--text-secondary)", marginBottom: "2rem", lineHeight: "1.7", maxWidth: "760px", margin: "0 auto 2rem auto" }}>
            Gerçek piyasa verileriyle alım-satım deneyimi yaşa; quiz, görev ve arkadaş ekleme akışlarıyla öğrenme sürecini oyunlaştır.
          </p>

          <div style={{ display: "flex", gap: "1rem", justifyContent: "center", flexWrap: "wrap" }}>
            {isAuthenticated ? (
              <Link to="/panel" className="btn btn-gold">
                Paneline Git
              </Link>
            ) : (
              <>
                <Link to="/giris" className="btn btn-ghost">
                  Giriş Yap
                </Link>
                <Link to="/kayit" className="btn btn-gold">
                  Hemen Kayıt Ol
                </Link>
              </>
            )}
          </div>
        </div>

        {/* Eğer kullanıcı giriş yapmışsa Portföy Özeti */}
        {isAuthenticated && (
          <div className="ticket" style={{ marginBottom: "3rem", backgroundColor: "var(--panel-raised)" }}>
            <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(150px, 1fr))", gap: "2rem" }}>
              <div>
                <div style={{ fontSize: "0.85rem", color: "var(--text-muted)", marginBottom: "0.5rem", textTransform: "uppercase", letterSpacing: "0.05em" }}>Cari Bakiye</div>
                <div style={{ fontSize: "1.8rem", fontWeight: "bold", color: "var(--gold-soft)" }}>₺50,000</div>
              </div>
              <div>
                <div style={{ fontSize: "0.85rem", color: "var(--text-muted)", marginBottom: "0.5rem", textTransform: "uppercase", letterSpacing: "0.05em" }}>Portföy Değeri</div>
                <div style={{ fontSize: "1.8rem", fontWeight: "bold", color: "var(--gain)" }}>₺62,350</div>
              </div>
              <div>
                <div style={{ fontSize: "0.85rem", color: "var(--text-muted)", marginBottom: "0.5rem", textTransform: "uppercase", letterSpacing: "0.05em" }}>Toplam Getiri</div>
                <div style={{ fontSize: "1.8rem", fontWeight: "bold", color: "var(--gain)" }}>+24.7%</div>
              </div>
              <div>
                <div style={{ fontSize: "0.85rem", color: "var(--text-muted)", marginBottom: "0.5rem", textTransform: "uppercase", letterSpacing: "0.05em" }}>Level &amp; XP</div>
                <div style={{ fontSize: "1.8rem", fontWeight: "bold", color: "var(--gold-soft)" }}>Level 5 • 2,450 XP</div>
              </div>
            </div>
          </div>
        )}

        {/* Hızlı Erişim Kartları */}
        <div className="grid-2" style={{ marginBottom: "3rem" }}>
          <Link to={isAuthenticated ? "/quiz" : "/giris"} className="action-card">
            <div className="action-card-icon">🧠</div>
            <h3>Quizler</h3>
            <p>DB'de kayıtlı quizleri görüntüle, tamamla ve XP kazan.</p>
          </Link>
          <Link to={isAuthenticated ? "/gorevler" : "/giris"} className="action-card">
            <div className="action-card-icon">🎯</div>
            <h3>Görevler</h3>
            <p>Aktif challenge'ları gör, kabul et ve ödülünü al.</p>
          </Link>
          <Link to={isAuthenticated ? "/friends" : "/giris"} className="action-card">
            <div className="action-card-icon">🤝</div>
            <h3>Arkadaşlık</h3>
            <p>Yeni arkadaş ekle, istekleri kabul et ve sosyal ağını büyüt.</p>
          </Link>
          <Link to={isAuthenticated ? "/favorites" : "/giris"} className="action-card">
            <div className="action-card-icon">⭐</div>
            <h3>Favoriler</h3>
            <p>İzlemek istediğin varlıkları favorilere ekle ve takip et.</p>
          </Link>
        </div>

        {/* Öne Çıkan Hisseler */}
        <div style={{ marginBottom: "3rem" }}>
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "1.5rem" }}>
            <h2 style={{ fontSize: "1.6rem", color: "var(--text-primary)", margin: 0 }}>Öne Çıkan Hisseler</h2>
            {isAuthenticated && (
              <Link to="/al-sat" style={{ color: "var(--gold-soft)", textDecoration: "none", fontWeight: "bold", fontSize: "0.95rem" }}>
                Tüm Hisseleri Gör →
              </Link>
            )}
          </div>

          {featuredStocks.length > 0 ? (
            <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fill, minmax(250px, 1fr))", gap: "1.5rem" }}>
              {featuredStocks.map((stock) => (
                <Link
                  key={stock.id}
                  to={`/hisse/${stock.id}`}
                  className="ticket"
                  style={{ 
                    display: "flex",
                    flexDirection: "column",
                    textDecoration: "none", 
                    transition: "all 0.3s ease",
                    cursor: "pointer", 
                    marginBottom: 0,
                    height: "100%"
                  }}
                  onMouseEnter={(e) => {
                    (e.currentTarget as HTMLElement).style.borderColor = "var(--gold)";
                    (e.currentTarget as HTMLElement).style.transform = "translateY(-4px)";
                  }}
                  onMouseLeave={(e) => {
                    (e.currentTarget as HTMLElement).style.borderColor = "var(--border)";
                    (e.currentTarget as HTMLElement).style.transform = "translateY(0)";
                  }}
                >
                  <div style={{ display: "flex", justifyContent: "space-between", alignItems: "start", marginBottom: "1rem" }}>
                    <div>
                      <div style={{ fontWeight: "bold", color: "var(--text-primary)", fontSize: "1.15rem", marginBottom: "0.25rem" }}>
                        {stock.symbol}
                      </div>
                      <div style={{ fontSize: "0.8rem", color: "var(--text-secondary)" }}>
                        {stock.name}
                      </div>
                    </div>
                    <span style={{ fontSize: "0.75rem", color: "var(--gold)", textTransform: "uppercase", fontWeight: "bold", opacity: 0.8 }}>
                      BIST
                    </span>
                  </div>
                  
                  <div style={{ marginTop: "auto" }}>
                    <div style={{ fontSize: "1.5rem", fontWeight: "bold", color: "var(--gold-soft)", marginBottom: "0.5rem" }}>
                      {currencyFormatter.format(stock.currentPrice)}
                    </div>
                    <div style={{ 
                      fontSize: "0.85rem", 
                      color: "var(--gain)",
                      display: "flex",
                      alignItems: "center",
                      gap: "0.25rem"
                    }}>
                      ↑ +{performanceFormatter.format(stock.changePercent || 0)}%
                    </div>
                  </div>
                </Link>
              ))}
            </div>
          ) : (
            <div className="ticket" style={{ textAlign: "center", color: "var(--text-secondary)" }}>
              Piyasa verileri yükleniyor...
            </div>
          )}
        </div>

        {/* Bilgi Bölümü */}
        <div className="ticket" style={{ marginBottom: "2rem", backgroundColor: "rgba(217, 164, 65, 0.05)", borderColor: "rgba(217, 164, 65, 0.2)" }}>
          <h3 style={{ color: "var(--gold-soft)", marginBottom: "1rem" }}>💡 Nasıl Başlanır?</h3>
          <ol style={{ color: "var(--text-secondary)", lineHeight: "1.8", margin: 0, paddingLeft: "1.5rem" }}>
            <li>Portföyüne başlangıç bakiyesiyle başla</li>
            <li>Gerçek piyasa verilerini kullanarak hisse satın al ve satış yap</li>
            <li>Quiz ve görevleri tamamlayarak XP ve ödüller kazan</li>
            <li>Arkadaş ekle ve sosyal sıralamada ilerle</li>
            <li>Finansal okuryazarlığını geliştir!</li>
          </ol>
        </div>
      </div>
    </div>
  );
}