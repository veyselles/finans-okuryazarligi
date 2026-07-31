import { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import Chart from "react-apexcharts";
import { getInstrument, getInstrumentHistory, buyInstrument, sellInstrument } from "@/api/foyyApi";
import { extractErrorMessage } from "@/api/client";
import { useSession } from "@/context/SessionContext";
import type { HistoricalPriceResponse, InstrumentResponse } from "@/types";

const currencyFormatter = new Intl.NumberFormat("tr-TR", {
  style: "currency",
  currency: "TRY",
});

export default function InstrumentDetailPage() {
  const { id } = useParams();
  const [instrument, setInstrument] = useState<InstrumentResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [chartData, setChartData] = useState<any[]>([]);
  const [hasHistory, setHasHistory] = useState(true);
  const { session, isAuthenticated } = useSession();
  const userId = session?.userId ?? null;

  const [side, setSide] = useState<'BUY' | 'SELL'>('BUY');
  const [quantity, setQuantity] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [tradeResult, setTradeResult] = useState<{ ok: boolean; message: string } | null>(null);

  useEffect(() => {
    if (id) {
      setLoading(true);
      getInstrument(Number(id))
        .then(async (data) => {
          setInstrument(data);
          const history = await getInstrumentHistory(data.id);
          const seriesData = history.map((entry: HistoricalPriceResponse) => ({
            x: new Date(entry.priceTimestamp).getTime(),
            y: [entry.openPrice, entry.highPrice, entry.lowPrice, entry.closePrice],
          }));
          setChartData([{ data: seriesData }]);
          setHasHistory(seriesData.length > 0);
        })
        .catch(err => console.error("Hisse detayı çekilemedi:", err))
        .finally(() => setLoading(false));
    }
  }, [id]);

  if (loading) {
    return <div className="center-page"><p className="text-secondary">Grafik yükleniyor…</p></div>;
  }

  if (!instrument) {
    return (
      <div className="center-page">
        <p className="text-[var(--loss)]">Hisse bulunamadı.</p>
        <Link to="/" className="btn mt-4">Panoya Dön</Link>
      </div>
    );
  }

  const chartOptions: ApexCharts.ApexOptions = {
    chart: {
      type: 'candlestick',
      background: 'transparent',
      toolbar: { show: false },
      animations: { enabled: false }
    },
    theme: { mode: 'dark' },
    title: {
      text: `${instrument.symbol} - Son 30 Günlük Fiyat Hareketi`,
      align: 'left',
      style: { color: 'var(--text-secondary)', fontSize: '14px', fontWeight: 'normal' }
    },
    xaxis: {
      type: 'datetime',
      labels: { style: { colors: '#888' } },
      axisBorder: { color: '#333' },
      axisTicks: { color: '#333' }
    },
    yaxis: {
      tooltip: { enabled: true },
      labels: {
        style: { colors: '#888' },
        formatter: (value) => currencyFormatter.format(value)
      }
    },
    grid: { borderColor: '#222' },
    plotOptions: {
      candlestick: {
        colors: {
          upward: 'var(--gain)',
          downward: 'var(--loss)'
        }
      }
    }
  };

  async function handleTrade(e: React.FormEvent) {
    e.preventDefault();
    if (!instrument || !quantity) return;
    if (!isAuthenticated || !userId) {
      setTradeResult({ ok: false, message: 'Önce giriş yapmalısınız.' });
      return;
    }
    setSubmitting(true);
    setTradeResult(null);
    const payload = { userId, instrumentId: instrument.id, quantity: Number(quantity) };
    try {
      const msg = side === 'BUY' ? await buyInstrument(payload) : await sellInstrument(payload);
      setTradeResult({ ok: true, message: msg });
    } catch (err) {
      setTradeResult({ ok: false, message: extractErrorMessage(err) });
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div>
      <span className="page-eyebrow">Teknik Analiz</span>
      <div className="flex justify-between items-end mb-6">
        <div>
          <h1 className="page-title" style={{ marginBottom:4 }}>{instrument.symbol}</h1>
          <p className="page-subtitle m-0">{instrument.name}</p>
        </div>
        <div className="text-right" style={{ marginBottom:10 }}>
          <span className="block text-3xl font-mono text-[var(--gold-soft)]">
            {currencyFormatter.format(instrument.currentPrice)}
          </span>
          <span className="text-sm text-gray-500"> Anlık Piyasa Fiyatı</span>
        </div>
      </div>

      <div className="ticket" style={{ padding: '1rem', minHeight: '400px'}}>
        <Chart
          options={chartOptions}
          series={chartData}
          type="candlestick"
          height={400}
        />
        {!hasHistory && (
          <p className="text-secondary mt-4">Tarihsel fiyat verisi henüz mevcut değil.</p>
        )}
      </div>

      <div className="mt-6">
        {isAuthenticated ? (
          <form onSubmit={handleTrade} className="ticket" style={{ padding: '1rem' }}>
            {tradeResult && (
              <div style={{ marginBottom: 10 }}>
                <div className={tradeResult.ok ? 'alert alert-success' : 'alert alert-error'}>
                  {tradeResult.message}
                </div>
              </div>
            )}

            <div style={{ display: 'flex', gap: 8, marginBottom: 8 }}>
              <button type="button" className={`btn ${side === 'BUY' ? 'btn-buy' : ''}`} onClick={() => setSide('BUY')}>Al (BUY)</button>
              <button type="button" className={`btn ${side === 'SELL' ? 'btn-sell' : ''}`} onClick={() => setSide('SELL')}>Sat (SELL)</button>
            </div>

            <div className="field-group">
              <label htmlFor="qty">Miktar (Lot)</label>
              <input id="qty" value={quantity} onChange={(e) => setQuantity(e.target.value)} placeholder="örn. 10" />
            </div>

            <button className={`btn btn-block ${side === 'BUY' ? 'btn-buy' : 'btn-sell'}`} disabled={submitting || !quantity} type="submit">
              {submitting ? 'İşleniyor…' : side === 'BUY' ? 'AL' : 'SAT'}
            </button>
          </form>
        ) : (
          <div className="ticket" style={{ padding: '1rem' }}>
            <p className="text-secondary" style={{ marginBottom: '1rem' }}>
              Hisse detaylarını görüntüleyebilirsiniz. İşlem yapmak için lütfen giriş yapın.
            </p>
            <Link to="/giris" className="btn btn-gold">
              Giriş Yap
            </Link>
          </div>
        )}
      </div>
    </div>
  );
}