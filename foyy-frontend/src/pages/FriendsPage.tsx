import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useSession } from "@/context/SessionContext";
import { getFriends, sendFriendRequestByUsername, acceptFriendRequest } from "@/api/foyyApi";
import { extractErrorMessage } from "@/api/client";
import Alert from "@/components/Alert";
import type { UserFriendResponse } from "@/types";

export default function FriendsPage() {
  const { session } = useSession();
  const [friends, setFriends] = useState<UserFriendResponse[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [email, setEmail] = useState("");

  async function load() {
    if (!session.userId) return;
    try {
      const data = await getFriends(session.userId);
      setFriends(data || []);
    } catch (e) {
      setError(extractErrorMessage(e));
    }
  }

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [session.userId]);

  async function handleSend() {
    setError(null);
    setSuccess(null);
    try {
      await sendFriendRequestByUsername(session.userId!, email);
      setEmail("");
      setSuccess("Arkadaş isteği gönderildi.");
      await load();
    } catch (e) {
      setError(extractErrorMessage(e));
    }
  }

  async function handleAccept(senderId: number) {
    setError(null);
    setSuccess(null);
    try {
      await acceptFriendRequest(session.userId!, senderId);
      setSuccess("Arkadaşlık isteği kabul edildi.");
      await load();
    } catch (e) {
      setError(extractErrorMessage(e));
    }
  }

  // Kabul edilmiş arkadaşları diğer kullanıcının ID'sine göre tekilleştiriyoruz
  const acceptedFriends = Array.from(
    new Map(
      friends
        .filter((f) => f.status === "ACCEPTED")
        .map((item) => {
          const otherId = item.userId === session.userId ? item.friendId : item.userId;
          return [otherId, item];
        })
    ).values()
  );

  const pendingIncoming = friends.filter((f) => f.status === "PENDING" && f.friendId === session.userId);
  const pendingOutgoing = friends.filter((f) => f.status === "PENDING" && f.userId === session.userId);

  return (
    <div>
      <span className="page-eyebrow">Sosyal Ağ</span>
      <h1 className="page-title">Arkadaşlar</h1>
      <p className="page-subtitle">
        Yeni arkadaş ekle, gelen istekleri kabul et ve sosyal ağını profesyonel bir şekilde yönet.
      </p>

      {error && <Alert kind="error">{error}</Alert>}
      {success && <Alert kind="success">{success}</Alert>}

      <div className="ticket">
        <div className="ticket-head">
          <div>
            <h2 className="ticket-title">Arkadaş Ekle</h2>
            <p className="ticket-desc">Kullanıcı adıyla arkadaşına davetiye gönder.</p>
          </div>
          <span className="ticket-id">POST /api/friends/request</span>
        </div>
        <div className="stack-sm">
          <input className="mono-input" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="foyy_ali" />
          <button className="btn btn-gold btn-block" onClick={handleSend} disabled={!email}>
            İstek Gönder
          </button>
        </div>
      </div>

      <div className="grid-2" style={{ marginTop: 24 }}>
        <div className="ticket" style={{ marginBottom: 0 }}>
          <div className="ticket-head">
            <div>
              <h2 className="ticket-title">Gelen İstekler</h2>
              <p className="ticket-desc">Onay bekleyen arkadaşlık davetleri.</p>
            </div>
          </div>
          {pendingIncoming.length === 0 ? (
            <p className="text-muted">Yeni gelen istek yok.</p>
          ) : (
            <div className="stack-sm">
              {pendingIncoming.map((item) => (
                <div key={`${item.userId}-${item.friendId}`} className="ledger-row" style={{ gridTemplateColumns: "1fr auto" }}>
                  <span>
                    <strong>@{item.userUsername}</strong> kullanıcısından gelen istek
                  </span>
                  <button className="btn btn-gold" onClick={() => handleAccept(item.userId)}>
                    Kabul Et
                  </button>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="ticket" style={{ marginBottom: 0 }}>
          <div className="ticket-head">
            <div>
              <h2 className="ticket-title">Arkadaşların</h2>
              <p className="ticket-desc">Onaylanmış arkadaşların listesi.</p>
            </div>
          </div>
          {acceptedFriends.length === 0 ? (
            <p className="text-muted">Henüz onaylanmış arkadaşın yok.</p>
          ) : (
            <div className="stack-sm">
              {acceptedFriends.map((item) => {
                const otherUsername = item.userId === session.userId ? item.friendUsername : item.userUsername;
                const otherId = item.userId === session.userId ? item.friendId : item.userId;
                return (
                  <div key={`${item.userId}-${item.friendId}`} className="ledger-row" style={{ gridTemplateColumns: "1fr auto" }}>
                    <span>
                      <strong>@{otherUsername}</strong> ile bağlantın aktif
                    </span>
                    <div style={{ display: "flex", gap: 10, alignItems: "center" }}>
                      <Link to={`/profil/${otherId}`} className="btn btn-ghost" style={{ padding: "6px 12px", fontSize: "0.85rem" }}>
                        Profili Gör
                      </Link>
                      <span className="badge badge-live">
                        <span className="badge-dot" /> Aktif
                      </span>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}