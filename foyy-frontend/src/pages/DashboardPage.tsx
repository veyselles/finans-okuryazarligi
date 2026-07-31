import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useSession } from "@/context/SessionContext";
import {
  getUserProfile,
  getWallet,
  getPortfolio,
  getInstruments,
  getAllLevels,
} from "@/api/foyyApi";
import { extractErrorMessage } from "@/api/client";
import Alert from "@/components/Alert";
import MarketTicker from "@/components/MarketTicker";
import type {
  UserResponse,
  WalletResponse,
  PortfolioResponse,
  InstrumentResponse,
  LevelResponse,
} from "@/types";

const currencyFormatter = new Intl.NumberFormat("tr-TR", {
  style: "currency",
  currency: "TRY",
  maximumFractionDigits: 2,
});

const numberFormatter = new Intl.NumberFormat("tr-TR", { maximumFractionDigits: 4 });

export default function DashboardPage() {
  const { session } = useSession();
  const userId = session.userId!;
  const navigate = useNavigate();

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [profile, setProfile] = useState<UserResponse | null>(null);
  const [wallet, setWallet] = useState<WalletResponse | null>(null);
  const [portfolio, setPortfolio] = useState<PortfolioResponse[]>([]);
  const [instruments, setInstruments] = useState<InstrumentResponse[]>([]);
  const [levels, setLevels] = useState<LevelResponse[]>([]);

  useEffect(() => {
    let cancelled = false;

    async function loadAll() {
      setLoading(true);
      setError(null);

      const [profileRes, walletRes, portfolioRes, instrumentsRes, levelsRes] =
        await Promise.allSettled([
          getUserProfile(userId),
          getWallet(userId, "TRY"),
          getPortfolio(userId),
          getInstruments(),
          getAllLevels(),
        ]);

      if (cancelled) return;

      const failures: string[] = [];

      if (profileRes.status === "fulfilled") setProfile(profileRes.value);
      else failures.push(`Profil: ${extractErrorMessage(profileRes.reason)}`);

      if (walletRes.status === "fulfilled") setWallet(walletRes.value);
      else failures.push(`Cüzdan: ${extractErrorMessage(walletRes.reason)}`);

      if (portfolioRes.status === "fulfilled") setPortfolio(portfolioRes.value);
      else failures.push(`Portföy: ${extractErrorMessage(portfolioRes.reason)}`);

      if (instrumentsRes.status === "fulfilled") setInstruments(instrumentsRes.value);
      else failures.push(`Hisseler: ${extractErrorMessage(instrumentsRes.reason)}`);

      if (levelsRes.status === "fulfilled") setLevels(levelsRes.value);
      else failures.push(`Seviyeler: ${extractErrorMessage(levelsRes.reason)}`);

      if (failures.length > 0) setError(failures.join(" · "));
      setLoading(false);
    }

    loadAll();
    return () => {
      cancelled = true;
    };
  }, [userId]);

  const instrumentMap = new Map(instruments.map((i) => [i.id, i]));
  const levelMap = new Map(levels.map((l) => [l.id, l]));
  const currentLevel = profile?.levelId ? levelMap.get(profile.levelId) : undefined;
  const nextLevel = currentLevel
    ? levels.find((l) => l.levelNumber === currentLevel.levelNumber + 1)
    : undefined;

  const holdingsValue = portfolio.reduce((sum, p) => {
    const instrument = instrumentMap.get(p.instrumentId);
    const price = instrument?.currentPrice ?? 0;
    return sum + price * p.quantity;
  }, 0);

  const totalCost = portfolio.reduce((sum, p) => sum + p.averageCost * p.quantity, 0);
  const totalGainLoss = holdingsValue - totalCost;
  const totalWealth = (wallet?.balance ?? 0) + holdingsValue;

  if (loading) {
    return (
      <div className="center-page">
        <p className="text-secondary">Panel yükleniyor…</p>
      </div>
    );
  }

  return (
    <div>
      <MarketTicker />
      
      <span className="page-eyebrow">Panel</span>
      <h1 className="page-title">Hoş geldin, {profile?.firstName ?? session.firstName}.</h1>
      <p className="page-subtitle">
        Cüzdanın, portföyün ve seviyen aşağıda özetlenmiştir.
      </p>

      {error && <Alert kind="error">{error}</Alert>}

      <div className="grid-2" style={{ marginBottom: 26 }}>
        <div className="ticket" style={{ marginBottom: 0 }}>
          <span className="page-eyebrow">Toplam Varlık</span>
          <h2 className="mono" style={{ fontSize: 28, marginBottom: 4 }}>
            {currencyFormatter.format(totalWealth)}
          </h2>
          <p className="text-muted" style={{ fontSize: 13 }}>
            Nakit: <span className="mono">{currencyFormatter.format(wallet?.balance ?? 0)}</span> · Portföy:{" "}
            <span className="mono">{currencyFormatter.format(holdingsValue)}</span>
          </p>
        </div>

        <div className="ticket" style={{ marginBottom: 0 }}>
          <div className="flex justify-between items-start">
            <div>
              <span className="page-eyebrow">Seviye</span>
              <h2 style={{ fontSize: 22, marginBottom: 4 }}>
                {currentLevel?.levelName ?? "—"} {" "}
                <span className="text-muted mono" style={{ fontSize: 14 }}>
                  · {profile?.xpPoints ?? 0} XP
                </span>
              </h2>

              {/* XP Progress Bar */}
              {currentLevel && nextLevel && profile?.xpPoints !== undefined && (() => {
                  const currentXp = profile.xpPoints ?? 0;
                  const start = currentLevel.requiredXp ?? 0;
                  const end = nextLevel.requiredXp ?? start + 1000;
                  const pct = Math.max(0, Math.min(100, Math.round(((currentXp - start) / (end - start)) * 100)));
                  return (
                    <div style={{ marginTop: 8 }}>
                      <div style={{ fontSize: 12, color: 'var(--text-muted)', marginBottom: 6 }}>İlerleme: <strong>{pct}%</strong></div>
                      <div style={{ background: 'var(--panel-raised)', height: 10, borderRadius: 6, overflow: 'hidden' }}>
                        <div style={{ width: `${pct}%`, height: '100%', background: 'linear-gradient(90deg, var(--gold-soft), var(--gold))' }} />
                      </div>
                    </div>
                  );
                })()
              }
            </div>
          </div>

          <p className="text-muted" style={{ fontSize: 13 }}>
            {nextLevel
              ? `${nextLevel.levelName} seviyesine ${Math.max(
                  0,
                  nextLevel.requiredXp - (profile?.xpPoints ?? 0)
                )} XP kaldı`
              : "En üst seviyedesin 🎉"}
          </p>
        </div>
      </div>

      <div className="grid-2" style={{ marginBottom: 34 }}>
        <Link to="/al-sat" className="action-card">
          <div className="action-card-icon">↕</div>
          <h3>Al / Sat (Piyasa)</h3>
          <p>Hisse listesinden seçip anlık fiyattan alım veya satım yap.</p>
        </Link>
        <Link to="/limit-emirler" className="action-card">
          <div className="action-card-icon">🎯</div>
          <h3>Limit Emirler</h3>
          <p>İstediğin alış/satış fiyatını belirle, hedefine ulaşınca otomatik gerçekleşsin.</p>
        </Link>
        <Link to="/quiz" className="action-card">
          <div className="action-card-icon">🧠</div>
          <h3>Günlük Quiz</h3>
          <p>Günde iki kez finans bilgini test et ve ekstra XP kazan.</p>
        </Link>
        <Link to="/gorevler" className="action-card">
          <div className="action-card-icon">🎯</div>
          <h3>Görevler</h3>
          <p>Aktif görevleri gör, kabul et, tamamla ve ödülünü al.</p>
        </Link>
        <Link to="/islemler" className="action-card">
          <div className="action-card-icon">📜</div>
          <h3>İşlem Geçmişi</h3>
          <p>Şimdiye kadar yaptığın tüm al/sat işlemlerini incele.</p>
        </Link>
        <Link to="/friends" className="action-card">
          <div className="action-card-icon">🤝</div>
          <h3>Arkadaşlar</h3>
          <p>Gelen istekleri kabul et ve sosyal ağını güçlendir.</p>
        </Link>
        <Link to="/favorites" className="action-card">
          <div className="action-card-icon">⭐</div>
          <h3>Favoriler</h3>
          <p>İzlemek istediğin varlıkları tek ekranda takip et.</p>
        </Link>
      </div>

      <div className="ticket-head" style={{ marginBottom: 12 }}>
        <div>
          <h2 className="ticket-title" style={{ fontSize: 17 }}>
            Portföyüm
          </h2>
        </div>
        {portfolio.length > 0 && (
          <span
            className="badge"
            style={{
              borderColor: totalGainLoss >= 0 ? "var(--gain)" : "var(--loss)",
              color: totalGainLoss >= 0 ? "var(--gain)" : "var(--loss)",
            }}
          >
            {totalGainLoss >= 0 ? "▲" : "▼"} {currencyFormatter.format(Math.abs(totalGainLoss))}
          </span>
        )}
      </div>

      {portfolio.length === 0 ? (
        <div className="ledger">
          <div className="ledger-row" style={{ gridTemplateColumns: "1fr" }}>
            <span className="text-muted">
              Henüz hiç hisse almadın. <Link to="/al-sat" style={{ color: "var(--gold-soft)" }}>Al/Sat</Link>{" "}
              sayfasından ilk işlemini yapabilirsin.
            </span>
          </div>
        </div>
      ) : (
        <div className="ledger">
          {portfolio.map((p) => {
            const instrument = instrumentMap.get(p.instrumentId);
            const currentPrice = instrument?.currentPrice ?? 0;
            const value = currentPrice * p.quantity;
            const gain = value - p.averageCost * p.quantity;
            return (
              <div 
                className="ledger-row" 
                key={p.instrumentId}
              >
                <span className="mono badge" style={{ borderColor: "var(--border)" }}>
                  {instrument?.symbol ?? `#${p.instrumentId}`}
                </span>
                <span>
                  {instrument?.name ?? "Bilinmeyen hisse"}
                  <span className="text-muted mono" style={{ marginLeft: 8, fontSize: 12 }}>
                    {numberFormatter.format(p.quantity)} adet · ort. maliyet{" "}
                    {currencyFormatter.format(p.averageCost)}
                  </span>
                </span>
                <span
                  className="mono"
                  style={{ color: gain >= 0 ? "var(--gain)" : "var(--loss)", fontSize: 13, textAlign: 'right' }}
                >
                  {currencyFormatter.format(value)}
                  <br />
                  <span style={{ fontSize: 11 }}>
                    {gain >= 0 ? "+" : ""}
                    {currencyFormatter.format(gain)}
                  </span>
                </span>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}