import { useEffect, useState } from "react";
import { useSession } from "@/context/SessionContext";
import { getDailyQuizStatus, submitDailyQuizSession } from "@/api/foyyApi";
import { extractErrorMessage } from "@/api/client";
import Alert from "@/components/Alert";
import type { DailyQuizStatusResponse, DailyQuizSessionResponse } from "@/types";

export default function QuizPage() {
  const { session } = useSession();
  const userId = session.userId!;

  const [status, setStatus] = useState<DailyQuizStatusResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);

  // Aktif oturumdaki tek soru odaklı akış
  const [activeSessionNumber, setActiveSessionNumber] = useState<number | null>(null);
  const [questionIndex, setQuestionIndex] = useState(0);
  const [answers, setAnswers] = useState<Record<number, number>>({});
  const [submitting, setSubmitting] = useState(false);

  async function loadStatus() {
    setLoading(true);
    setError(null);
    try {
      const data = await getDailyQuizStatus(userId);
      setStatus(data);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadStatus();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [userId]);

  function handleStartSession(s: DailyQuizSessionResponse) {
    setError(null);
    setSuccessMsg(null);
    setAnswers({});
    setQuestionIndex(0);
    setActiveSessionNumber(s.sessionNumber);
  }

  function handleCloseSession() {
    setActiveSessionNumber(null);
    setAnswers({});
    setQuestionIndex(0);
  }

  function handleSelectOption(questionId: number, optionId: number) {
    setAnswers((prev) => ({ ...prev, [questionId]: optionId }));
  }

  async function handleSubmitSession(activeSession: DailyQuizSessionResponse) {
    setSubmitting(true);
    setError(null);
    try {
      const payload = {
        userId,
        sessionNumber: activeSession.sessionNumber,
        answers: activeSession.questions.map((q) => ({
          questionId: q.id,
          selectedOptionIndex: answers[q.id],
        })),
      };
      const updated = await submitDailyQuizSession(payload);
      setStatus(updated);
      const finished = updated.sessions.find((s) => s.sessionNumber === activeSession.sessionNumber);
      setSuccessMsg(
        finished
          ? `Oturumu tamamladın! ${finished.correctCount}/${finished.totalQuestions} doğru · +${finished.xpEarned} XP kazandın.`
          : "Oturum tamamlandı."
      );
      handleCloseSession();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) {
    return (
      <div className="center-page" style={{ padding: "60px 0", textAlign: "center" }}>
        <p className="text-secondary">Günlük quiz yükleniyor…</p>
      </div>
    );
  }

  const activeSession = status?.sessions.find((s) => s.sessionNumber === activeSessionNumber) ?? null;
  const activeQuestion = activeSession?.questions[questionIndex];

  return (
    <div style={{ maxWidth: 640, margin: "0 auto", paddingBottom: 40 }}>
      <span className="page-eyebrow">Finansal Okuryazarlık</span>
      <h1 className="page-title">Günlük Quiz</h1>
      <p className="page-subtitle">
        Her gün 2 oturumda toplam 6 soru cevaplayabilirsin (3 + 3). Her doğru cevap XP ve
        bakiye kazandırır — ödülün hemen hesabına işlenir.
      </p>

      {error && <div style={{ marginBottom: 16 }}><Alert kind="error">{error}</Alert></div>}
      {successMsg && !activeSession && (
        <div style={{ marginBottom: 16 }}><Alert kind="success">{successMsg}</Alert></div>
      )}

      {!activeSession && status && (
        <>
          <div className="ticket" style={{ marginBottom: 20, textAlign: "center" }}>
            <span className="page-eyebrow">Bugünkü İlerleme</span>
            <p style={{ fontSize: "1.4rem", fontWeight: 700, margin: "6px 0" }}>
              {status.totalAnsweredToday} / {status.totalQuestionsToday} soru cevaplandı
            </p>
            <p className="hint" style={{ margin: 0 }}>
              Bugün toplam <strong>{status.totalCorrectToday}</strong> doğru cevap ve{" "}
              <strong>{status.totalXpEarnedToday} XP</strong> kazandın.
            </p>
          </div>

          <div className="quiz-session-grid">
            {status.sessions.map((s) => (
              <div key={s.sessionNumber} className="ticket" style={{ marginBottom: 0, textAlign: "center" }}>
                <h2 className="ticket-title" style={{ fontSize: "1.05rem" }}>
                  {s.sessionNumber}. Oturum
                </h2>
                <p className="hint" style={{ marginBottom: 14 }}>
                  {s.totalQuestions} soru
                </p>

                {s.completed ? (
                  <span className="badge badge-live" style={{ justifyContent: "center" }}>
                    <span className="badge-dot" /> Tamamlandı · {s.correctCount}/{s.totalQuestions} doğru · +{s.xpEarned} XP
                  </span>
                ) : (
                  <button className="btn btn-gold btn-block" onClick={() => handleStartSession(s)}>
                    Oturumu Başlat
                  </button>
                )}
              </div>
            ))}
          </div>

          {status.allSessionsCompleted && (
            <div className="ticket" style={{ marginTop: 20, textAlign: "center" }}>
              <p className="text-muted" style={{ margin: 0 }}>
                Harika! Bugünkü 6 soruyu da tamamladın. Yarın yeni sorularla tekrar gel.
              </p>
            </div>
          )}
        </>
      )}

      {activeSession && activeQuestion && (
        <div className="ticket quiz-session-card">
          <div className="quiz-progress-dots">
            {activeSession.questions.map((q, idx) => (
              <span
                key={q.id}
                className={
                  "quiz-progress-dot" +
                  (idx === questionIndex ? " active" : "") +
                  (answers[q.id] != null && idx < questionIndex ? " done" : "")
                }
              />
            ))}
          </div>

          <p className="hint" style={{ textAlign: "center", marginBottom: 6 }}>
            Soru {questionIndex + 1} / {activeSession.questions.length}
          </p>

          <p style={{ fontSize: "1.05rem", fontWeight: 600, textAlign: "center", margin: "10px 0 20px" }}>
            {activeQuestion.questionText}
          </p>

          <div>
            {(activeQuestion.options ?? []).map((option) => {
              const isSelected = answers[activeQuestion.id] === option.id;
              return (
                <button
                  key={option.id}
                  type="button"
                  className={"quiz-option-btn" + (isSelected ? " selected" : "")}
                  onClick={() => handleSelectOption(activeQuestion.id, option.id)}
                >
                  <span className="quiz-option-label">{option.label}</span>
                  <span>{option.optionText}</span>
                </button>
              );
            })}
          </div>

          <div style={{ display: "flex", gap: 10, marginTop: 16 }}>
            <button className="btn btn-ghost" onClick={handleCloseSession} disabled={submitting} style={{ flex: 1 }}>
              Vazgeç
            </button>

            {questionIndex > 0 && (
              <button
                className="btn btn-ghost"
                onClick={() => setQuestionIndex((i) => Math.max(0, i - 1))}
                disabled={submitting}
                style={{ flex: 1 }}
              >
                Geri
              </button>
            )}

            {questionIndex < activeSession.questions.length - 1 ? (
              <button
                className="btn btn-gold"
                style={{ flex: 2 }}
                disabled={answers[activeQuestion.id] == null || submitting}
                onClick={() => setQuestionIndex((i) => i + 1)}
              >
                İleri
              </button>
            ) : (
              <button
                className="btn btn-gold"
                style={{ flex: 2 }}
                disabled={
                  submitting ||
                  activeSession.questions.some((q) => answers[q.id] == null)
                }
                onClick={() => handleSubmitSession(activeSession)}
              >
                {submitting ? "Gönderiliyor…" : "Oturumu Bitir"}
              </button>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
