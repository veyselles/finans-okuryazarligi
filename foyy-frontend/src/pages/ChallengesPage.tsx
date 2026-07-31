import { useEffect, useState } from "react";
import { useSession } from "@/context/SessionContext";
import {
  getAllChallenges,
  getMyChallenges,
  acceptChallenge,
  completeChallenge,
  getChallengeProgress,
} from "@/api/foyyApi";
import { extractErrorMessage } from "@/api/client";
import Alert from "@/components/Alert";
import type { ChallengeResponse, UserChallengeResponse, ChallengeProgressResponse, Difficulty } from "@/types";

const currencyFormatter = new Intl.NumberFormat("tr-TR", {
  style: "currency",
  currency: "TRY",
  maximumFractionDigits: 2,
});

const difficultyLabel: Record<Difficulty, string> = {
  EASY: "Kolay",
  MEDIUM: "Orta",
  HARD: "Zor",
};

const criteriaLabel: Record<string, string> = {
  FIRST_PURCHASE: "İlk alım işlemi",
  DISTINCT_INSTRUMENT_TYPES: "Farklı hisse türü",
  MONTHLY_EARNINGS: "Bu ayki satış kazancı (TRY)",
  FRIEND_INVITES: "Kabul edilen arkadaşlık isteği",
  QUIZ_CATEGORIES_COMPLETED: "Tamamlanan quiz kategorisi",
};

const formatDate = (value?: string | null) => {
  if (!value) return "—";
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? value : date.toLocaleString("tr-TR", { dateStyle: "medium", timeStyle: "short" });
};

export default function ChallengesPage() {
  const { session } = useSession();
  const userId = session.userId!;

  const [challenges, setChallenges] = useState<ChallengeResponse[]>([]);
  const [myStatuses, setMyStatuses] = useState<Map<number, UserChallengeResponse>>(new Map());
  const [progressMap, setProgressMap] = useState<Map<number, ChallengeProgressResponse>>(new Map());
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [busyId, setBusyId] = useState<number | null>(null);
  const [feedback, setFeedback] = useState<{ ok: boolean; message: string } | null>(null);

  async function loadData() {
    setLoading(true);
    setLoadError(null);
    const [allRes, mineRes] = await Promise.allSettled([
      getAllChallenges(),
      getMyChallenges(userId),
    ]);

    const failures: string[] = [];
    if (allRes.status === "fulfilled") setChallenges(allRes.value);
    else failures.push(extractErrorMessage(allRes.reason));

    if (mineRes.status === "fulfilled") {
      setMyStatuses(new Map(mineRes.value.map((m) => [m.challengeId, m])));
    } else {
      failures.push(extractErrorMessage(mineRes.reason));
    }

    if (failures.length > 0) setLoadError(failures.join(" · "));
    setLoading(false);

    // Kabul edilmiş ama henüz tamamlanmamış, otomatik doğrulama şartı olan görevler
    // için sistemin gerçek ilerlemesini çekelim (kullanıcının "tamamla" demesini
    // beklemeden şeffaf şekilde göstermek için).
    if (allRes.status === "fulfilled" && mineRes.status === "fulfilled") {
      const accepted = mineRes.value.filter((m) => m.status === "ACCEPTED");
      const challengesById = new Map(allRes.value.map((c) => [c.id, c]));
      const toFetch = accepted.filter((m) => {
        const c = challengesById.get(m.challengeId);
        return c?.criteriaType && c.criteriaType !== "NONE";
      });

      const results = await Promise.allSettled(
        toFetch.map((m) => getChallengeProgress(m.challengeId, userId))
      );
      const nextProgress = new Map<number, ChallengeProgressResponse>();
      results.forEach((r) => {
        if (r.status === "fulfilled") {
          nextProgress.set(r.value.challengeId, r.value);
        }
      });
      setProgressMap(nextProgress);
    }
  }

  useEffect(() => {
    loadData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [userId]);

  async function handleAccept(challengeId: number) {
    setBusyId(challengeId);
    setFeedback(null);
    try {
      const message = await acceptChallenge(challengeId, userId);
      setFeedback({ ok: true, message });
      await loadData();
    } catch (err) {
      setFeedback({ ok: false, message: extractErrorMessage(err) });
    } finally {
      setBusyId(null);
    }
  }

  async function handleComplete(challengeId: number) {
    setBusyId(challengeId);
    setFeedback(null);
    try {
      const message = await completeChallenge(challengeId, userId);
      setFeedback({ ok: true, message });
      await loadData();
    } catch (err) {
      setFeedback({ ok: false, message: extractErrorMessage(err) });
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div>
      <span className="page-eyebrow">Oyunlaştırma</span>
      <h1 className="page-title">Görevler</h1>
      <p className="page-subtitle">
        Görevleri kabul et, şartını gerçekten sağla — sistem işlemlerini otomatik kontrol eder ve
        şart tutuyorsa XP ile nakit ödülün cüzdanına eklenir.
      </p>

      {loadError && <Alert kind="error">{loadError}</Alert>}
      {feedback && <Alert kind={feedback.ok ? "success" : "error"}>{feedback.message}</Alert>}

      {loading ? (
        <p className="text-secondary">Görevler yükleniyor…</p>
      ) : challenges.length === 0 ? (
        <Alert kind="info">Sistemde henüz tanımlı görev yok.</Alert>
      ) : (
        <div className="grid-2">
          {challenges.map((c) => {
            const mine = myStatuses.get(c.id);
            const isBusy = busyId === c.id;
            return (
              <div className="ticket" key={c.id} style={{ marginBottom: 0 }}>
                <div className="ticket-head">
                  <div>
                    <h2 className="ticket-title">{c.title}</h2>
                    <p className="ticket-desc">{c.description}</p>
                  </div>
                  <span
                    className="ticket-id"
                    style={{
                      color:
                        c.difficulty === "HARD"
                          ? "var(--loss)"
                          : c.difficulty === "MEDIUM"
                          ? "var(--gold-soft)"
                          : "var(--gain)",
                      borderColor: "currentColor",
                    }}
                  >
                    {difficultyLabel[c.difficulty] ?? c.difficulty}
                  </span>
                </div>

                <div className="stack-sm" style={{ marginBottom: 16 }}>
                  <p className="text-secondary mono" style={{ fontSize: 13, marginBottom: 0 }}>
                    Ödül: {currencyFormatter.format(c.rewardAmount)} + {c.rewardXp} XP
                  </p>
                  <p className="hint">
                    Başlangıç: <strong>{formatDate(c.startAt)}</strong> · Bitiş: <strong>{formatDate(c.endAt)}</strong>
                  </p>
                  {c.creatorId ? (
                    <p className="hint">Oluşturan: <strong>#{c.creatorId}</strong></p>
                  ) : null}
                </div>

                {mine?.status === "COMPLETED" ? (
                  <span className="badge badge-live">
                    <span className="badge-dot" /> Tamamlandı • Ödül alındı
                  </span>
                ) : mine?.status === "ACCEPTED" ? (
                  <div className="stack-sm">
                    <span
                      className="badge"
                      style={{ backgroundColor: "var(--panel-raised)", color: "var(--text-secondary)" }}
                    >
                      Kabul edildi • Şartını sağladıysan tamamla
                    </span>
                    {(() => {
                      const progress = progressMap.get(c.id);
                      if (!progress || c.criteriaType === "NONE" || !c.criteriaType) return null;
                      const pct = progress.targetValue > 0
                        ? Math.min(100, (progress.currentValue / progress.targetValue) * 100)
                        : 0;
                      return (
                        <div>
                          <div className="hint" style={{ marginBottom: 4, display: "flex", justifyContent: "space-between", fontSize: "0.85rem" }}>
                            <span>{criteriaLabel[progress.criteriaType] ?? "İlerleme"}</span>
                            <strong style={{ color: progress.completed ? "var(--gain)" : "var(--gold)" }}>
                              {progress.currentValue} / {progress.targetValue}
                            </strong>
                          </div>
                          <div style={{ height: 6, borderRadius: 999, background: "var(--border-soft)", overflow: "hidden" }}>
                            <div
                              style={{
                                height: "100%",
                                borderRadius: 999,
                                background: progress.completed ? "var(--gain)" : "var(--gold)",
                                width: `${pct}%`,
                                transition: "width 0.25s ease",
                              }}
                            />
                          </div>
                        </div>
                      );
                    })()}
                    <button
                      className="btn btn-gold btn-block"
                      disabled={isBusy}
                      onClick={() => handleComplete(c.id)}
                    >
                      {isBusy ? "Tamamlanıyor…" : "Görevi Tamamla ve Ödülü Al"}
                    </button>
                  </div>
                ) : (
                  <button
                    className="btn btn-ghost btn-block"
                    disabled={isBusy}
                    onClick={() => handleAccept(c.id)}
                  >
                    {isBusy ? "Kabul ediliyor…" : "Görevi kabul et"}
                  </button>
                )}
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
