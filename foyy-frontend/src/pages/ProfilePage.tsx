import { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import { useSession } from "@/context/SessionContext";
import { 
  getUserProfile, 
  getAllLevels, 
  getFriends, 
  sendFriendRequestByUsername,
  acceptFriendRequest,
  getWatchlist,
} from "@/api/foyyApi";
import { extractErrorMessage } from "@/api/client";
import Alert from "@/components/Alert";
import type { UserResponse, LevelResponse, UserFriendResponse, WatchlistResponse } from "@/types";

export default function ProfilePage() {
  const { session } = useSession();
  const { userId: userIdParam } = useParams();
  const viewedUserId = userIdParam ? Number(userIdParam) : session.userId!;
  const isOwnProfile = viewedUserId === session.userId;

  const [profile, setProfile] = useState<UserResponse | null>(null);
  const [levels, setLevels] = useState<LevelResponse[]>([]);
  const [friends, setFriends] = useState<UserFriendResponse[]>([]);
  const [favorites, setFavorites] = useState<WatchlistResponse[]>([]);
    
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);
  
  const [newFriendId, setNewFriendId] = useState("");
  const [showAddForm, setShowAddForm] = useState(false);

  useEffect(() => {
    async function loadProfileData() {
      setLoading(true);
      setError(null);

      // Promise.allSettled kullanarak bir servis patlasa bile diğerlerinin verisini gösteriyoruz
      const [profileRes, levelsRes, friendsRes, favoritesRes] = await Promise.allSettled([
        getUserProfile(viewedUserId),
        getAllLevels(),
        getFriends(isOwnProfile ? viewedUserId : session.userId!),
        getWatchlist(viewedUserId),
      ]);

      const errors: string[] = [];

      if (profileRes.status === "fulfilled") {
        setProfile(profileRes.value);
      } else {
        errors.push(`Profil: ${extractErrorMessage(profileRes.reason)}`);
      }

      if (levelsRes.status === "fulfilled") {
        setLevels(levelsRes.value);
      } else {
        errors.push(`Seviyeler: ${extractErrorMessage(levelsRes.reason)}`);
      }

      if (friendsRes.status === "fulfilled") {
        setFriends(friendsRes.value);
      } else {
        // Arkadaş endpoint'i henüz backend'de hazır değilse sayfayı patlatmasın, sessizce boş geçsin
        console.warn("Arkadaşlar yüklenemedi:", extractErrorMessage(friendsRes.reason));
      }

      if (favoritesRes.status === "fulfilled") {
        setFavorites(favoritesRes.value);
      } else {
        console.warn("Favoriler yüklenemedi:", extractErrorMessage(favoritesRes.reason));
      }

      if (errors.length > 0) {
        setError(errors.join(" · "));
      }

      setLoading(false);
    }

    loadProfileData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [viewedUserId, isOwnProfile]);

  const handleSendRequest = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newFriendId) return;
    
    setError(null);
    setMsg(null);
    
    try {
      await sendFriendRequestByUsername(session.userId!, newFriendId.trim());
      setMsg("Arkadaşlık isteği başarıyla gönderildi.");
      setNewFriendId("");
      setShowAddForm(false);
      const updatedFriends = await getFriends(session.userId!).catch(() => []);
      setFriends(updatedFriends);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const handleAcceptRequest = async (friendId: number) => {
    setError(null);
    setMsg(null);
    
    try {
      await acceptFriendRequest(session.userId!, friendId);
      setMsg("Arkadaşlık isteği kabul edildi.");
      const updatedFriends = await getFriends(session.userId!).catch(() => []);
      setFriends(updatedFriends);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  if (loading) {
    return <div className="center-page"><p className="text-secondary">Profil yükleniyor…</p></div>;
  }

  const levelMap = new Map(levels.map((l) => [l.id, l]));
  const currentLevel = profile?.levelId ? levelMap.get(profile.levelId) : undefined;
  const nextLevel = currentLevel
    ? levels.find((l) => l.levelNumber === currentLevel.levelNumber + 1)
    : undefined;

  const currentXp = profile?.xpPoints ?? 0;
  const prevLevelXp = currentLevel?.requiredXp ?? 0;
  const targetXp = nextLevel?.requiredXp ?? currentXp;
  
  const xpProgress = nextLevel 
    ? Math.min(100, Math.max(0, ((currentXp - prevLevelXp) / (targetXp - prevLevelXp)) * 100))
    : 100;

  const isAlreadyFriend = friends.some((f) => {
    const otherId = f.userId === session.userId ? f.friendId : f.userId;
    return otherId === viewedUserId && f.status === "ACCEPTED";
  });
  const isPendingWithViewed = friends.some((f) => {
    const otherId = f.userId === session.userId ? f.friendId : f.userId;
    return otherId === viewedUserId && f.status === "PENDING";
  });

  return (
    <div>
      <span className="page-eyebrow">Yatırımcı Kimliği</span>
      <h1 className="page-title">
        {isOwnProfile ? "Profilim" : `@${profile?.username ?? "kullanıcı"} Profili`}
      </h1>

      {error && <div style={{ marginBottom: "1rem" }}><Alert kind="error">{error}</Alert></div>}
      {msg && <div style={{ marginBottom: "1rem" }}><Alert kind="success">{msg}</Alert></div>}

      <div className="grid-2" style={{ gap: "2rem", alignItems: "start", marginBottom: "2rem" }}>
        
        {/* SOL: KİMLİK VE SEVİYE */}
        <div className="ticket" style={{ marginBottom: 0 }}>
          <div className="flex items-center gap-4 border-b border-gray-800 pb-4 mb-4">
            <div className="w-16 h-16 bg-[var(--gold-soft)] text-[#0a0a0a] rounded-full flex items-center justify-center text-2xl font-bold">
              {profile?.firstName ? profile.firstName.charAt(0) : "?"}
              {profile?.lastName ? profile.lastName.charAt(0) : ""}
            </div>
            <div>
              <h2 className="text-2xl font-bold">{profile?.firstName ?? session.firstName} {profile?.lastName ?? ""}</h2>
              {isOwnProfile && <p className="text-gray-400">{profile?.email ?? session.email}</p>}
              <p className="text-xs text-gray-500 mt-1">Kullanıcı Adı: <span className="mono">@{profile?.username ?? session.username ?? "anon"}</span></p>
            </div>

            {!isOwnProfile && !isAlreadyFriend && (
              <button
                className="btn btn-gold"
                style={{ marginLeft: "auto", padding: "0.5rem 1rem", fontSize: "0.85rem" }}
                disabled={isPendingWithViewed}
                onClick={async () => {
                  if (!profile?.username) return;
                  setError(null);
                  setMsg(null);
                  try {
                    await sendFriendRequestByUsername(session.userId!, profile.username);
                    setMsg("Arkadaşlık isteği gönderildi.");
                    const updated = await getFriends(session.userId!).catch(() => []);
                    setFriends(updated);
                  } catch (err) {
                    setError(extractErrorMessage(err));
                  }
                }}
              >
                {isPendingWithViewed ? "İstek Gönderildi" : "+ Arkadaş Ekle"}
              </button>
            )}
          </div>

          <div>
            <div className="flex justify-between items-end mb-2">
              <span className="text-lg font-semibold text-[var(--gold-soft)]">
                {currentLevel?.levelName ?? "Çaylak"}
              </span>
              <span className="mono text-sm text-gray-400">
                {currentXp} / {targetXp} XP
              </span>
            </div>
            
            <div className="w-full bg-gray-800 rounded-full h-3 mb-2 overflow-hidden border border-gray-700">
              <div 
                className="bg-[var(--gold-soft)] h-3 transition-all duration-1000 ease-out" 
                style={{ width: `${xpProgress}%` }}
              ></div>
            </div>
            
            <p className="text-xs text-gray-500 text-right">
              {nextLevel ? `Bir sonraki seviyeye ${targetXp - currentXp} XP kaldı.` : "Maksimum seviyeye ulaştınız!"}
            </p>
          </div>
        </div>

        {/* SAĞ: ARKADAŞLAR (sadece kendi profilinde) VEYA FAVORİLER ÖZETİ */}
        {isOwnProfile ? (
          <div className="ticket" style={{ marginBottom: 0 }}>
            <div className="flex justify-between items-center mb-4">
              <h2 className="ticket-title">Arkadaşlarım</h2>
              <button 
                className="btn" 
                onClick={() => setShowAddForm(!showAddForm)}
                style={{ padding: '0.4rem 0.8rem', fontSize: '0.8rem' }}
              >
                {showAddForm ? "İptal" : "+ Arkadaş Ekle"}
              </button>
            </div>

            {showAddForm && (
              <form onSubmit={handleSendRequest} className="flex flex-col gap-2 mb-4 p-4 bg-gray-800/50 rounded-lg border border-gray-700">
                <label className="text-sm text-gray-400">Arkadaş eklemek için kullanıcı adını gir</label>
                <input
                  type="text"
                  placeholder="foyy_ali"
                  value={newFriendId}
                  onChange={(e) => setNewFriendId(e.target.value)}
                  className="flex-1 bg-transparent border border-gray-600 rounded px-3 py-2 text-sm outline-none focus:border-[var(--gold-soft)]"
                  required
                />
                <button 
                  type="submit" 
                  className="bg-[var(--gold-soft)] text-black px-4 py-2 rounded text-sm font-bold cursor-pointer"
                >
                  Gönder
                </button>
              </form>
            )}

            <div className="flex flex-col gap-3">
              {friends.length === 0 ? (
                <p className="text-muted text-sm text-center py-4">Henüz arkadaş eklemedin.</p>
              ) : (
                friends.map((friend) => {
                  const isIncoming = friend.friendId === session.userId && friend.status === "PENDING";
                  const otherUsername = friend.userId === session.userId ? friend.friendUsername : friend.userUsername;
                  const otherId = friend.userId === session.userId ? friend.friendId : friend.userId;

                  return (
                    <div key={`${friend.userId}-${friend.friendId}`} className="flex justify-between items-center p-3 bg-[var(--panel-raised)] rounded-lg border border-gray-800">
                      <Link
                        to={`/profil/${otherId}`}
                        className="flex items-center gap-3"
                        style={{ textDecoration: "none", color: "inherit" }}
                      >
                        <div className="w-10 h-10 bg-gray-700 rounded-full flex items-center justify-center font-bold text-gray-300">
                          @{otherUsername}
                        </div>
                        <div>
                          <span className="block font-semibold">@{otherUsername}</span>
                          {friend.status === "PENDING" ? (
                            <span className="text-xs text-yellow-500">İstek Bekliyor</span>
                          ) : (
                            <span className="text-xs text-[var(--gold-soft)]">Arkadaş</span>
                          )}
                        </div>
                      </Link>
                      
                      <div className="flex items-center gap-3">
                        <div className="mono text-sm text-gray-400">
                          {isIncoming ? "Sana geldi" : "Gönderildi"}
                        </div>
                        {isIncoming && (
                          <button 
                            onClick={() => handleAcceptRequest(otherId)}
                            className="bg-green-600 hover:bg-green-500 text-white text-xs px-2 py-1 rounded transition-colors cursor-pointer"
                          >
                            Kabul Et
                          </button>
                        )}
                      </div>
                    </div>
                  );
                })
              )}
            </div>
          </div>
        ) : (
          <div className="ticket" style={{ marginBottom: 0 }}>
            <h2 className="ticket-title mb-4">Favori Hisseleri</h2>
            {favorites.length === 0 ? (
              <p className="text-muted text-sm text-center py-4">Bu kullanıcının henüz favori hissesi yok.</p>
            ) : (
              <div className="flex flex-col gap-3">
                {favorites.map((f) => (
                  <div key={f.id} className="flex justify-between items-center p-3 bg-[var(--panel-raised)] rounded-lg border border-gray-800">
                    <strong>{f.instrumentName ?? `#${f.instrumentId}`}</strong>
                    <span className="hint" style={{ margin: 0 }}>
                      {new Date(f.addedAt).toLocaleDateString("tr-TR")}
                    </span>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

      </div>

      {/* Kendi profilinde de favori hisseleri ayrıca göster */}
      {isOwnProfile && (
        <div className="ticket">
          <h2 className="ticket-title mb-4">Favori Hisselerim</h2>
          {favorites.length === 0 ? (
            <p className="text-muted text-sm text-center py-4">Henüz favori hisse eklemedin.</p>
          ) : (
            <div className="flex flex-col gap-3">
              {favorites.map((f) => (
                <div key={f.id} className="flex justify-between items-center p-3 bg-[var(--panel-raised)] rounded-lg border border-gray-800">
                  <strong>{f.instrumentName ?? `#${f.instrumentId}`}</strong>
                  <span className="hint" style={{ margin: 0 }}>
                    {new Date(f.addedAt).toLocaleDateString("tr-TR")}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
}