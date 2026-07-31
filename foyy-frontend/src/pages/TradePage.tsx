import { useEffect, useMemo, useState, type FormEvent } from "react";
import { Link } from "react-router-dom";
import { useSession } from "@/context/SessionContext";
import { buyInstrument, sellInstrument, getInstruments, getPortfolio, getWallet } from "@/api/foyyApi";
import { extractErrorMessage } from "@/api/client";
import Alert from "@/components/Alert";
import MarketTicker from "@/components/MarketTicker";
import type { InstrumentResponse, PortfolioResponse, WalletResponse } from "@/types";

type Side = "BUY" | "SELL";

const currencyFormatter = new Intl.NumberFormat("tr-TR", {
  style: "currency",
  currency: "TRY",
  maximumFractionDigits: 2,
});

export default function TradePage() {
  const { session } = useSession();
  const userId = session.userId!;

  const [instruments, setInstruments] = useState<InstrumentResponse[]>([]);
  const [portfolio, setPortfolio] = useState<PortfolioResponse[]>([]);
  const [wallet, setWallet] = useState<WalletResponse | null>(null);
  
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);

  const [side, setSide] = useState<Side>("BUY");
  const [instrumentId, setInstrumentId] = useState<string>("");
  const [filter, setFilter] = useState<string>("");
  const [quantity, setQuantity] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [result, setResult] = useState<{ ok: boolean; message: string } | null>(null);

  async function loadData() {
    setLoading(true);
    setLoadError(null);
    const [instrumentsRes, portfolioRes, walletRes] = await Promise.allSettled([
      getInstruments(),
      getPortfolio(userId),
      getWallet(userId, "TRY"),
    ]);

    if (instrumentsRes.status === "fulfilled") {
      setInstruments(instrumentsRes.value);
      if (instrumentsRes.value.length > 0 && !instrumentId) {
        setInstrumentId(String(instrumentsRes.value[0].id));
      }
    } else {
      setLoadError(extractErrorMessage(instrumentsRes.reason));
    }

    if (portfolioRes.status === "fulfilled") {
      setPortfolio(portfolioRes.value);
    } else if (instrumentsRes.status === "fulfilled") {
      setLoadError(extractErrorMessage(portfolioRes.reason));
    }
    
    if (walletRes.status === "fulfilled") {
      setWallet(walletRes.value);
    }

    setLoading(false);
  }

  useEffect(() => {
    loadData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [userId]);

  const ownedInstrumentIds = useMemo(() => {
    return new Set(
      portfolio.filter((p) => p.quantity > 0).map((p) => p.instrumentId)
    );
  }, [portfolio]);

  const availableInstruments = useMemo(() => {
    if (side === "SELL") {
      return instruments.filter((i) => ownedInstrumentIds.has(i.id));
    }
    return instruments;
  }, [side, instruments, ownedInstrumentIds]);

  const filteredInstruments = useMemo(() => {
    const q = filter.trim().toLowerCase();
    if (!q) return availableInstruments;
    return availableInstruments.filter((i) =>
      i.name.toLowerCase().includes(q) || i.symbol.toLowerCase().includes(q)
    );
  }, [availableInstruments, filter]);

  useEffect(() => {
    if (filteredInstruments.length > 0) {
      const isStillAvailable = filteredInstruments.some(
        (i) => i.id === Number(instrumentId)
      );
      if (!isStillAvailable) {
        setInstrumentId(String(filteredInstruments[0].id));
      }
    } else {
      setInstrumentId("");
    }
  }, [filteredInstruments, instrumentId]);

  const selectedInstrument = instruments.find((i) => i.id === Number(instrumentId));
  const ownedQuantity = useMemo(() => {
    const holding = portfolio.find((p) => p.instrumentId === Number(instrumentId));
    return holding?.quantity ?? 0;
  }, [portfolio, instrumentId]);

  const estimatedTotal =
    selectedInstrument && quantity ? selectedInstrument.currentPrice * Number(quantity) : null;

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!instrumentId || !quantity) return;

    setSubmitting(true);
    setResult(null);

    const payload = {
      userId,
      instrumentId: Number(instrumentId),
      quantity: Number(quantity),
    };

    try {
      const message =
        side === "BUY" ? await buyInstrument(payload) : await sellInstrument(payload);
      setResult({ ok: true, message });
      setQuantity("");
      loadData(); // İşlem sonrası portföyü ve cüzdanı güncelle
    } catch (err) {
      setResult({ ok: false, message: extractErrorMessage(err) });
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div>
      <MarketTicker />
      <span className="page-eyebrow">Piyasa</span>
      <h1 className="page-title">Al / Sat Tahtası</h1>

      {loadError && <Alert kind="error">{loadError}</Alert>}

      {!loading && instruments.length === 0 ? (
        <Alert kind="info">
          Sistemde henüz hiç hisse yok. Önce BIST 100 verisini çekmelisin.
        </Alert>
      ) : (
        <div className="grid-2" style={{ gap: "2rem", alignItems: "start" }}>
          
          {/* SOL KOLON: İŞLEM FORMU */}
          <div className="ticket" style={{ marginBottom: 0 }}>
            <div className="ticket-head">
              <div>
                <h2 className="ticket-title">Emir Girişi</h2>
                <p className="ticket-desc">Piyasa fiyatından anında gerçekleşir.</p>
              </div>
            </div>

            <form onSubmit={handleSubmit} className="stack-sm">
              {result && <Alert kind={result.ok ? "success" : "error"}>{result.message}</Alert>}

              <div className="field-group">
                <div style={{ display: "flex", gap: 10 }}>
                  <button
                    type="button"
                    className="btn"
                    style={{
                      flex: 1,
                      background: side === "BUY" ? "var(--gain)" : "var(--panel-raised)",
                      color: side === "BUY" ? "#06251f" : "var(--text-secondary)",
                      border: side === "BUY" ? "1px solid var(--gain)" : "1px solid var(--border)"
                    }}
                    onClick={() => setSide("BUY")}
                  >
                    Al (BUY)
                  </button>
                  <button
                    type="button"
                    className="btn"
                    style={{
                      flex: 1,
                      background: side === "SELL" ? "var(--loss)" : "var(--panel-raised)",
                      color: side === "SELL" ? "#300a07" : "var(--text-secondary)",
                      border: side === "SELL" ? "1px solid var(--loss)" : "1px solid var(--border)"
                    }}
                    onClick={() => setSide("SELL")}
                  >
                    Sat (SELL)
                  </button>
                </div>
              </div>

              <div className="field-group">
                <label htmlFor="instrumentFilter">Hisse Ara</label>
                <input
                  id="instrumentFilter"
                  placeholder="Sembol veya isim ile ara..."
                  value={filter}
                  onChange={(e) => setFilter(e.target.value)}
                />
              </div>

              <div className="field-group">
                <label htmlFor="instrumentId">Hisse Senedi</label>
                <select
                  id="instrumentId"
                  required
                  disabled={filteredInstruments.length === 0}
                  value={instrumentId}
                  onChange={(e) => setInstrumentId(e.target.value)}
                >
                  {filteredInstruments.length === 0 ? (
                    <option value="">Eşleşen hisse bulunmuyor</option>
                  ) : (
                    filteredInstruments.map((i) => (
                      <option key={i.id} value={i.id}>
                        {i.symbol} — {i.name}
                      </option>
                    ))
                  )}
                </select>
                {side === "SELL" && filteredInstruments.length === 0 && (
                  <span className="hint" style={{ color: "var(--loss)" }}>
                    Portföyünüzde henüz satabileceğiniz bir hisse bulunmuyor.
                  </span>
                )}
              </div>

              <div className="field-group">
                <label htmlFor="quantity">Lot (Miktar)</label>
                <input
                  id="quantity"
                  required
                  className="mono-input"
                  inputMode="decimal"
                  value={quantity}
                  onChange={(e) => setQuantity(e.target.value)}
                  placeholder="ör. 10"
                  disabled={availableInstruments.length === 0}
                />
              </div>

              {/* Tutar Özeti */}
              <div className="flex justify-between items-center py-4 border-t border-gray-800 mt-2">
                <span className="text-gray-400">İşlem Tutarı:</span>
                <span className="font-mono text-lg font-bold">
                  {estimatedTotal !== null ? currencyFormatter.format(estimatedTotal) : "₺0,00"}
                </span>
              </div>

              <button
                className={`btn btn-block ${side === "BUY" ? "btn-buy" : "btn-sell"}`}
                disabled={submitting || loading || availableInstruments.length === 0 || !quantity || Number(quantity) <= 0}
                type="submit"
                style={{ height: '48px', fontSize: '1.1rem' }}
              >
                {submitting ? "Gönderiliyor…" : side === "BUY" ? "AL" : "SAT"}
              </button>
            </form>
          </div>

          {/* SAĞ KOLON: SEÇİLİ HİSSE & PORTFÖY ÖZETİ */}
          <div className="flex flex-col gap-6">
            <div className="ticket" style={{ marginBottom: 0 }}>
              <span className="page-eyebrow">Seçili Hisse</span>
              {selectedInstrument ? (
                <>
                  <div className="flex justify-between items-baseline mb-2">
                    <h2 className="text-3xl font-bold">{selectedInstrument.symbol}</h2>
                    <span className="mono text-2xl text-[var(--gold-soft)]">
                      {currencyFormatter.format(selectedInstrument.currentPrice)}
                    </span>
                  </div>
                  <p className="text-gray-400 mb-4">{selectedInstrument.name}</p>
                  
                  <Link 
                    to={`/hisse/${selectedInstrument.id}`}
                    className="text-sm font-semibold text-[var(--gold-soft)] hover:underline"
                  >
                    Detaylı Grafiği İncele →
                  </Link>
                </>
              ) : (
                <p className="text-gray-500">Listeden bir hisse seçin.</p>
              )}
            </div>

            <div className="ticket" style={{ marginBottom: 0 }}>
              <span className="page-eyebrow">Cüzdan & Pozisyon</span>
              <div className="flex flex-col gap-3 mt-3">
                <div className="flex justify-between border-b border-gray-800 pb-2">
                  <span className="text-gray-400">Kullanılabilir Bakiye:</span>
                  <span className="mono font-semibold">
                    {currencyFormatter.format(wallet?.balance ?? 0)}
                  </span>
                </div>
                <div className="flex justify-between pb-2">
                  <span className="text-gray-400">Bu Hissedeki Pozisyonun:</span>
                  <span className="mono font-semibold">
                    {ownedQuantity} Lot
                  </span>
                </div>
                {ownedQuantity > 0 && selectedInstrument && (
                  <div className="flex justify-between text-sm">
                    <span className="text-gray-500">Mevcut Pozisyon Değeri:</span>
                    <span className="mono text-gray-400">
                      {currencyFormatter.format(ownedQuantity * selectedInstrument.currentPrice)}
                    </span>
                  </div>
                )}
              </div>
            </div>
          </div>
          
        </div>
      )}
    </div>
  );
}