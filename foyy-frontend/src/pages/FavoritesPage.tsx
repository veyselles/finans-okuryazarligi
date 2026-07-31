import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useSession } from "@/context/SessionContext";
import { getWatchlist, addToWatchlist, removeFromWatchlist, getInstruments } from "@/api/foyyApi";
import { extractErrorMessage } from "@/api/client";
import Alert from "@/components/Alert";
import type { InstrumentResponse, WatchlistResponse } from "@/types";

export default function FavoritesPage() {
  const { session } = useSession();
  const navigate = useNavigate();

  const [items, setItems] = useState<WatchlistResponse[]>([]);
  const [instruments, setInstruments] = useState<InstrumentResponse[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  // Arama kutusu: kullanıcı isim/sembol yazar, sonuçlardan tıklayarak seçer.
  // Artık ham "Instrument ID" alanı yok — seçim yapılınca ID otomatik set edilir.
  const [query, setQuery] = useState("");
  const [selected, setSelected] = useState<InstrumentResponse | null>(null);
  const [adding, setAdding] = useState(false);
  const [removingId, setRemovingId] = useState<number | null>(null);

  async function load() {
    if (!session.userId) return;
    setLoading(true);
    setError(null);
    try {
      const [watchlistData, instrumentsData] = await Promise.all([
        getWatchlist(session.userId),
        getInstruments(),
      ]);
      setItems(watchlistData || []);
      setInstruments(instrumentsData || []);
    } catch (e) {
      setError(extractErrorMessage(e));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [session.userId]);

  const favoriteInstrumentIds = useMemo(
    () => new Set(items.map((i) => i.instrumentId).filter((id): id is number => typeof id === "number")),
    [items]
  );

  const searchResults = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return [];
    return instruments
      .filter(
        (i) =>
          i.name.toLowerCase().includes(q) ||
          i.symbol.toLowerCase().includes(q)
      )
      .filter((i) => !favoriteInstrumentIds.has(i.id))
      .slice(0, 8);
  }, [instruments, query, favoriteInstrumentIds]);

  function handleSelect(instrument: InstrumentResponse) {
    setSelected(instrument);
    setQuery(`${instrument.name} (${instrument.symbol})`);
  }

  async function handleAdd() {
    if (!selected || !session.userId) return;
    setAdding(true);
    setError(null);
    try {
      await addToWatchlist({
        userId: session.userId,
        instrumentId: selected.id,
        instrumentName: selected.name,
      });
      setSelected(null);
      setQuery("");
      await load();
    } catch (e) {
      setError(extractErrorMessage(e));
    } finally {
      setAdding(false);
    }
  }

  async function handleRemove(instrumentId: number, instrumentName?: string | null) {
    if (!session.userId) return;
    setRemovingId(instrumentId);
    setError(null);
    try {
      await removeFromWatchlist({
        userId: session.userId,
        instrumentId,
        instrumentName: instrumentName ?? undefined,
      });
      await load();
    } catch (e) {
      setError(extractErrorMessage(e));
    } finally {
      setRemovingId(null);
    }
  }

  return (
    <div style={{ maxWidth: 700, margin: "0 auto" }}>
      <span className="page-eyebrow">İzleme Listesi</span>
      <h1 className="page-title">Favoriler</h1>
      <p className="page-subtitle">
        Bir hisse, döviz veya emtia ara, sonuçlardan seçip favorilerine ekle.
      </p>

      {error && (
        <div style={{ marginBottom: 16 }}>
          <Alert kind="error">{error}</Alert>
        </div>
      )}

      <div className="ticket">
        <div className="ticket-head">
          <h2 className="ticket-title">Favoriye Ekle</h2>
        </div>
        <div className="stack-sm" style={{ position: "relative" }}>
          <input
            type="text"
            value={query}
            onChange={(e) => {
              setQuery(e.target.value);
              setSelected(null);
            }}
            placeholder="Varlık adı veya sembolü ile ara (ör: ASELSAN veya ASELS)"
            style={{ width: "100%" }}
          />

          {query.trim() && !selected && (
            <div
              className="ticket"
              style={{
                position: "absolute",
                top: "100%",
                left: 0,
                right: 0,
                zIndex: 10,
                marginTop: 4,
                padding: 6,
                maxHeight: 260,
                overflowY: "auto",
              }}
            >
              {searchResults.length === 0 ? (
                <p className="text-secondary" style={{ padding: 8, marginBottom: 0 }}>
                  Eşleşen varlık bulunamadı.
                </p>
              ) : (
                searchResults.map((i) => (
                  <button
                    key={i.id}
                    type="button"
                    className="btn-ghost"
                    onClick={() => handleSelect(i)}
                    style={{
                      display: "flex",
                      justifyContent: "space-between",
                      width: "100%",
                      textAlign: "left",
                      padding: "8px 10px",
                      borderRadius: 8,
                      border: "none",
                      background: "transparent",
                      cursor: "pointer",
                    }}
                  >
                    <span>{i.name}</span>
                    <span className="text-secondary mono">{i.symbol}</span>
                  </button>
                ))
              )}
            </div>
          )}

          <button
            className="btn btn-gold"
            onClick={handleAdd}
            disabled={!selected || adding}
            style={{ marginTop: 8 }}
          >
            {adding ? "Ekleniyor…" : selected ? `${selected.symbol} favorilere ekle` : "Önce arama yapıp seç"}
          </button>
        </div>
      </div>

      <div style={{ marginTop: 24 }}>
        <h2 className="ticket-title" style={{ fontSize: "1.05rem" }}>Favori Varlıklar</h2>
        {loading ? (
          <p className="text-secondary">Yükleniyor…</p>
        ) : items.length === 0 ? (
          <p className="text-secondary">Henüz favori eklemedin. Yukarıdan arama yaparak başlayabilirsin.</p>
        ) : (
          <ul style={{ listStyle: "none", padding: 0, marginTop: 12 }}>
            {items.map((i) => (
              <li
                key={i.id}
                className="ticket cursor-pointer hover:bg-gray-800 transition-colors"
                style={{ 
                  display: "flex", 
                  justifyContent: "space-between", 
                  alignItems: "center", 
                  marginBottom: 10, 
                  padding: "12px 16px",
                  cursor: "pointer"
                }}
                onClick={() => navigate(`/hisse/${i.instrumentId}`)}
              >
                <div>
                  <strong>{i.instrumentName ?? `#${i.instrumentId}`}</strong>
                  <p className="hint" style={{ margin: 0 }}>
                    Eklenme: {new Date(i.addedAt).toLocaleString("tr-TR")}
                  </p>
                </div>
                <button
                  className="btn btn-ghost"
                  disabled={removingId === i.instrumentId}
                  onClick={(e) => {
                    e.stopPropagation(); 
                    handleRemove(i.instrumentId!, i.instrumentName);
                  }}
                >
                  {removingId === i.instrumentId ? "Kaldırılıyor…" : "Kaldır"}
                </button>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}