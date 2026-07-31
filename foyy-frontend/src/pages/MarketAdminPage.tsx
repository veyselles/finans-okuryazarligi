import { useState } from "react";
import { updateMarketPrices } from "@/api/foyyApi";
import { extractErrorMessage } from "@/api/client";
import Alert from "@/components/Alert";

export default function MarketAdminPage() {
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<{ ok: boolean; message: string } | null>(null);

  async function handleUpdate() {
    setLoading(true);
    setResult(null);
    try {
      const message = await updateMarketPrices();
      setResult({ ok: true, message });
    } catch (err) {
      setResult({ ok: false, message: extractErrorMessage(err) });
    } finally {
      setLoading(false);
    }
  }

  return (
    <div>
      <span className="page-eyebrow">Piyasa Verisi</span>
      <h1 className="page-title">BIST 100 fiyatlarını güncelle</h1>
      <p className="page-subtitle">
        Bu, CollectAPI üzerinden BIST 100 verisini çekip <code className="inline">INSTRUMENTS</code> ve{" "}
        <code className="inline">HISTORICAL_PRICES</code> tablolarına yazan işlemi tetikler. Backend'de
        zaten 4 saatte bir otomatik de çalışıyor (<code className="inline">@Scheduled</code>); bu buton
        manuel tetikleme içindir.
      </p>

      <div className="ticket">
        <div className="ticket-head">
          <div>
            <h2 className="ticket-title">Manuel Tetikleme</h2>
            <p className="ticket-desc">CollectAPI anahtarı backend tarafında saklanıyor</p>
          </div>
          <span className="ticket-id">POST /api/market/update-prices</span>
        </div>

        {result && <Alert kind={result.ok ? "success" : "error"}>{result.message}</Alert>}

        <button className="btn btn-gold btn-block" disabled={loading} onClick={handleUpdate}>
          {loading ? "Fiyatlar çekiliyor…" : "Fiyatları şimdi güncelle"}
        </button>
      </div>

      <Alert kind="info">
        Bu uç nokta herhangi bir yetki kontrolü yapmıyor — herkes tetikleyebilir. Gerçek bir ortamda bunu
        sadece admin rolüne veya bir zamanlayıcı servisine açman gerekir (bkz. mesajın sonundaki backend
        notları).
      </Alert>
    </div>
  );
}
