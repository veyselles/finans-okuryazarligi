import { useEffect, useMemo, useState, type FormEvent } from "react";
import { useSession } from "@/context/SessionContext";
import {
  getInstruments,
  getPortfolio,
  createLimitOrder,
  getLimitOrders,
  cancelLimitOrder,
} from "@/api/foyyApi";
import { extractErrorMessage } from "@/api/client";
import Alert from "@/components/Alert";
import type { InstrumentResponse, PortfolioResponse, LimitOrderResponse, TransactionType } from "@/types";

const currencyFormatter = new Intl.NumberFormat("tr-TR", {
  style: "currency",
  currency: "TRY",
  maximumFractionDigits: 2,
});

const statusLabel: Record<string, string> = {
  PENDING: "Bekliyor",
  PARTIAL: "Kısmi Gerçekleşti",
  COMPLETED: "Gerçekleşti",
  CANCELLED: "İptal Edildi",
};

export default function LimitOrdersPage() {
  const { session } = useSession();
  const userId = session.userId!;

  const [instruments, setInstruments] = useState<InstrumentResponse[]>([]);
  const [portfolio, setPortfolio] = useState<PortfolioResponse[]>([]);
  const [orders, setOrders] = useState<LimitOrderResponse[]>([]);

  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);

  const [orderType, setOrderType] = useState<TransactionType>("BUY");
  const [instrumentId, setInstrumentId] = useState("");
  const [targetPrice, setTargetPrice] = useState("");
  const [quantity, setQuantity] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [feedback, setFeedback] = useState<{ ok: boolean; message: string } | null>(null);
  const [cancellingId, setCancellingId] = useState<number | null>(null);

  async function loadData() {
    setLoading(true);
    setLoadError(null);
    const [instrumentsRes, portfolioRes, ordersRes] = await Promise.allSettled([
      getInstruments(),
      getPortfolio(userId),
      getLimitOrders(userId),
    ]);

    if (instrumentsRes.status === "fulfilled") {
      setInstruments(instrumentsRes.value);
      if (instrumentsRes.value.length > 0 && !instrumentId) {
        setInstrumentId(String(instrumentsRes.value[0].id));
      }
    } else {
      setLoadError(extractErrorMessage(instrumentsRes.reason));
    }

    if (portfolioRes.status === "fulfilled") setPortfolio(portfolioRes.value);
    if (ordersRes.status === "fulfilled") setOrders(ordersRes.value);

    setLoading(false);
  }

  useEffect(() => {
    loadData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [userId]);

  const ownedInstrumentIds = useMemo(
    () => new Set(portfolio.filter((p) => p.quantity > 0).map((p) => p.instrumentId)),
    [portfolio]
  );

  const availableInstruments = useMemo(() => {
    if (orderType === "SELL") {
      return instruments.filter((i) => ownedInstrumentIds.has(i.id));
    }
    return instruments;
  }, [orderType, instruments, ownedInstrumentIds]);

  const selectedInstrument = instruments.find((i) => i.id === Number(instrumentId));
  const estimatedTotal =
    targetPrice && quantity ? Number(targetPrice) * Number(quantity) : null;

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!instrumentId || !targetPrice || !quantity) return;

    setSubmitting(true);
    setFeedback(null);
    try {
      await createLimitOrder({
        userId,
        instrumentId: Number(instrumentId),
        orderType,
        targetPrice: Number(targetPrice),
        quantity: Number(quantity),
      });
      setFeedback({ ok: true, message: "Limit emrin oluşturuldu. Fiyat şartı sağlandığında otomatik gerçekleşecek." });
      setTargetPrice("");
      setQuantity("");
      await loadData();
    } catch (err) {
      setFeedback({ ok: false, message: extractErrorMessage(err) });
    } finally {
      setSubmitting(false);
    }
  }

  async function handleCancel(orderId: number) {
    setCancellingId(orderId);
    setFeedback(null);
    try {
      await cancelLimitOrder(orderId, userId);
      await loadData();
    } catch (err) {
      setFeedback({ ok: false, message: extractErrorMessage(err) });
    } finally {
      setCancellingId(null);
    }
  }

  const pendingOrders = orders.filter((o) => o.status === "PENDING" || o.status === "PARTIAL");
  const historyOrders = orders.filter((o) => o.status === "COMPLETED" || o.status === "CANCELLED");

  return (
    <div>
      <span className="page-eyebrow">Gelişmiş Emir</span>
      <h1 className="page-title">Limit Emirler</h1>
      <p className="page-subtitle">
        İstediğin alış veya satış fiyatını belirle; piyasa fiyatı hedefine ulaştığında emrin
        otomatik olarak gerçekleşir. Bekleyen emirlerini burada takip edebilirsin.
      </p>

      {loadError && <Alert kind="error">{loadError}</Alert>}

      <div className="grid-2" style={{ gap: "2rem", alignItems: "start" }}>
        {/* SOL: EMİR FORMU */}
        <div className="ticket" style={{ marginBottom: 0 }}>
          <div className="ticket-head">
            <div>
              <h2 className="ticket-title">Yeni Limit Emir</h2>
              <p className="ticket-desc">Belirlediğin fiyat şartı sağlanınca otomatik işlem yapılır.</p>
            </div>
          </div>

          <form onSubmit={handleSubmit} className="stack-sm">
            {feedback && <Alert kind={feedback.ok ? "success" : "error"}>{feedback.message}</Alert>}

            <div className="field-group">
              <div style={{ display: "flex", gap: 10 }}>
                <button
                  type="button"
                  className="btn"
                  style={{
                    flex: 1,
                    background: orderType === "BUY" ? "var(--gain)" : "var(--panel-raised)",
                    color: orderType === "BUY" ? "#06251f" : "var(--text-secondary)",
                    border: orderType === "BUY" ? "1px solid var(--gain)" : "1px solid var(--border)",
                  }}
                  onClick={() => setOrderType("BUY")}
                >
                  Alış Limit
                </button>
                <button
                  type="button"
                  className="btn"
                  style={{
                    flex: 1,
                    background: orderType === "SELL" ? "var(--loss)" : "var(--panel-raised)",
                    color: orderType === "SELL" ? "#300a07" : "var(--text-secondary)",
                    border: orderType === "SELL" ? "1px solid var(--loss)" : "1px solid var(--border)",
                  }}
                  onClick={() => setOrderType("SELL")}
                >
                  Satış Limit
                </button>
              </div>
            </div>

            <div className="field-group">
              <label htmlFor="limitInstrument">Hisse Senedi</label>
              <select
                id="limitInstrument"
                required
                disabled={availableInstruments.length === 0}
                value={instrumentId}
                onChange={(e) => setInstrumentId(e.target.value)}
              >
                {availableInstruments.length === 0 ? (
                  <option value="">Uygun hisse bulunmuyor</option>
                ) : (
                  availableInstruments.map((i) => (
                    <option key={i.id} value={i.id}>
                      {i.symbol} — {i.name}
                    </option>
                  ))
                )}
              </select>
              {orderType === "SELL" && availableInstruments.length === 0 && (
                <span className="hint" style={{ color: "var(--loss)" }}>
                  Satış limit emri için önce portföyünde bir hisse olması gerekir.
                </span>
              )}
            </div>

            {selectedInstrument && (
              <p className="hint" style={{ margin: 0 }}>
                Güncel fiyat: <strong className="mono">{currencyFormatter.format(selectedInstrument.currentPrice)}</strong>
              </p>
            )}

            <div className="field-group">
              <label htmlFor="targetPrice">Hedef Fiyat (TRY)</label>
              <input
                id="targetPrice"
                required
                className="mono-input"
                inputMode="decimal"
                value={targetPrice}
                onChange={(e) => setTargetPrice(e.target.value)}
                placeholder="ör. 45.50"
              />
            </div>

            <div className="field-group">
              <label htmlFor="limitQuantity">Lot (Miktar)</label>
              <input
                id="limitQuantity"
                required
                className="mono-input"
                inputMode="decimal"
                value={quantity}
                onChange={(e) => setQuantity(e.target.value)}
                placeholder="ör. 10"
                disabled={availableInstruments.length === 0}
              />
            </div>

            <div className="flex justify-between items-center py-4 border-t border-gray-800 mt-2">
              <span className="text-gray-400">Tahmini Tutar:</span>
              <span className="font-mono text-lg font-bold">
                {estimatedTotal !== null ? currencyFormatter.format(estimatedTotal) : "₺0,00"}
              </span>
            </div>

            <button
              className={`btn btn-block ${orderType === "BUY" ? "btn-buy" : "btn-sell"}`}
              disabled={submitting || loading || availableInstruments.length === 0 || !targetPrice || !quantity}
              type="submit"
              style={{ height: 48, fontSize: "1.05rem" }}
            >
              {submitting ? "Oluşturuluyor…" : "Limit Emri Oluştur"}
            </button>
          </form>
        </div>

        {/* SAĞ: BEKLEYEN VE GEÇMİŞ EMİRLER */}
        <div className="flex flex-col gap-6">
          <div className="ticket" style={{ marginBottom: 0 }}>
            <span className="page-eyebrow">Bekleyen Emirler</span>
            {pendingOrders.length === 0 ? (
              <p className="text-muted" style={{ marginTop: 10 }}>Şu anda bekleyen limit emrin yok.</p>
            ) : (
              <div className="stack-sm" style={{ marginTop: 10 }}>
                {pendingOrders.map((o) => (
                  <div key={o.id} className="ledger-row" style={{ gridTemplateColumns: "1fr auto" }}>
                    <div>
                      <strong>
                        {o.orderType === "BUY" ? "Alış" : "Satış"} · {o.instrumentSymbol}
                      </strong>
                      <p className="hint" style={{ margin: "2px 0 0" }}>
                        {o.quantity} lot @ {currencyFormatter.format(o.targetPrice)}
                        {o.currentPrice != null && (
                          <> · güncel: {currencyFormatter.format(o.currentPrice)}</>
                        )}
                      </p>
                    </div>
                    <button
                      className="btn btn-ghost"
                      disabled={cancellingId === o.id}
                      onClick={() => handleCancel(o.id)}
                    >
                      {cancellingId === o.id ? "İptal ediliyor…" : "İptal Et"}
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>

          <div className="ticket" style={{ marginBottom: 0 }}>
            <span className="page-eyebrow">Geçmiş</span>
            {historyOrders.length === 0 ? (
              <p className="text-muted" style={{ marginTop: 10 }}>Henüz gerçekleşmiş veya iptal edilmiş emrin yok.</p>
            ) : (
              <div className="stack-sm" style={{ marginTop: 10 }}>
                {historyOrders.map((o) => (
                  <div key={o.id} className="ledger-row" style={{ gridTemplateColumns: "1fr auto" }}>
                    <div>
                      <strong>
                        {o.orderType === "BUY" ? "Alış" : "Satış"} · {o.instrumentSymbol}
                      </strong>
                      <p className="hint" style={{ margin: "2px 0 0" }}>
                        {o.quantity} lot @ {currencyFormatter.format(o.targetPrice)}
                      </p>
                    </div>
                    <span
                      className="badge"
                      style={{
                        color: o.status === "COMPLETED" ? "var(--gain)" : "var(--text-muted)",
                        borderColor: "currentColor",
                      }}
                    >
                      {statusLabel[o.status] ?? o.status}
                    </span>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
