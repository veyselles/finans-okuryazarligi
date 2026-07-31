import { useEffect, useState } from "react";
import { useSession } from "@/context/SessionContext";
import { getTransactions, getInstruments } from "@/api/foyyApi";
import { extractErrorMessage } from "@/api/client";
import Alert from "@/components/Alert";
import type { TransactionResponse, InstrumentResponse } from "@/types";

const currencyFormatter = new Intl.NumberFormat("tr-TR", {
  style: "currency",
  currency: "TRY",
  maximumFractionDigits: 2,
});

const dateFormatter = new Intl.DateTimeFormat("tr-TR", {
  dateStyle: "medium",
  timeStyle: "short",
});

export default function TransactionsPage() {
  const { session } = useSession();
  const userId = session.userId!;

  const [transactions, setTransactions] = useState<TransactionResponse[]>([]);
  const [instruments, setInstruments] = useState<InstrumentResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function load() {
      setLoading(true);
      setError(null);

      const [txRes, instrumentsRes] = await Promise.allSettled([
        getTransactions(userId),
        getInstruments(),
      ]);

      if (cancelled) return;

      const failures: string[] = [];
      if (txRes.status === "fulfilled") setTransactions(txRes.value);
      else failures.push(extractErrorMessage(txRes.reason));

      if (instrumentsRes.status === "fulfilled") setInstruments(instrumentsRes.value);
      else failures.push(extractErrorMessage(instrumentsRes.reason));

      if (failures.length > 0) setError(failures.join(" · "));
      setLoading(false);
    }

    load();
    return () => {
      cancelled = true;
    };
  }, [userId]);

  const instrumentMap = new Map(instruments.map((i) => [i.id, i]));

  return (
    <div>
      <span className="page-eyebrow">Geçmiş</span>
      <h1 className="page-title">İşlem Geçmişi</h1>
      <p className="page-subtitle">Şimdiye kadar yaptığın tüm al/sat işlemleri, en yeniden en eskiye.</p>

      {error && <Alert kind="error">{error}</Alert>}

      {loading ? (
        <p className="text-secondary">Yükleniyor…</p>
      ) : transactions.length === 0 ? (
        <Alert kind="info">Henüz hiç işlem yapmadın.</Alert>
      ) : (
        <div className="ledger">
          {transactions.map((tx) => {
            const instrument = instrumentMap.get(tx.instrumentId);
            const isBuy = tx.transactionType === "BUY";
            return (
              <div className="ledger-row" key={tx.id}>
                <span
                  className="badge"
                  style={{
                    borderColor: isBuy ? "var(--gain)" : "var(--loss)",
                    color: isBuy ? "var(--gain)" : "var(--loss)",
                  }}
                >
                  {isBuy ? "AL" : "SAT"}
                </span>
                <span>
                  {instrument?.symbol ?? `#${tx.instrumentId}`}
                  <span className="text-muted mono" style={{ marginLeft: 8, fontSize: 12 }}>
                    {tx.quantity} adet @ {currencyFormatter.format(tx.price)} ·{" "}
                    {dateFormatter.format(new Date(tx.transactionDate))}
                  </span>
                </span>
                <span className="mono" style={{ fontSize: 13 }}>
                  {currencyFormatter.format(tx.totalAmount)}
                </span>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
