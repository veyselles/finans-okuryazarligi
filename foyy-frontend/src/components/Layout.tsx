import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useSession } from "@/context/SessionContext";
import { useEffect, useRef, useState } from "react";
import {
  getNotifications,
  getUnreadNotificationCount,
  markNotificationAsRead,
  markAllNotificationsAsRead,
} from "@/api/foyyApi";
import type { NotificationResponse } from "@/types";

const navItems = [
  { to: "/panel", label: "Panel" },
  { to: "/al-sat", label: "Al / Sat" },
  { to: "/limit-emirler", label: "Limit Emirler" },
  { to: "/islemler", label: "İşlemler" },
  { to: "/favorites", label: "Favoriler" },
];

function formatRelativeTime(iso: string): string {
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) return "";
  const diffMs = Date.now() - date.getTime();
  const diffMin = Math.floor(diffMs / 60000);
  if (diffMin < 1) return "az önce";
  if (diffMin < 60) return `${diffMin} dk önce`;
  const diffHour = Math.floor(diffMin / 60);
  if (diffHour < 24) return `${diffHour} sa önce`;
  const diffDay = Math.floor(diffHour / 24);
  return `${diffDay} gün önce`;
}

export default function Layout() {
  const { session, isAuthenticated, clearSession } = useSession();
  const navigate = useNavigate();
  const [showProfileMenu, setShowProfileMenu] = useState(false);
  const [showNotifications, setShowNotifications] = useState(false);
  const [notifications, setNotifications] = useState<NotificationResponse[]>([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const bellRef = useRef<HTMLDivElement | null>(null);

  const initials = isAuthenticated
    ? `${session.firstName?.[0] ?? ""}${session.lastName?.[0] ?? ""}`.toUpperCase() || "?"
    : "";

  function handleLogout() {
    clearSession();
    navigate("/giris");
  }

  const profileMenuItems = [
    { to: "/gorevler", label: "Görevler" },
    { to: "/quiz", label: "Quizler" },
    { to: "/friends", label: "Arkadaşlar" },
    { to: "/profil", label: "Profilim" },
  ];

  // Bildirimleri periyodik olarak yükle (giriş yapmış kullanıcı için)
  useEffect(() => {
    if (!isAuthenticated || !session.userId) return;

    let cancelled = false;

    async function refreshUnreadCount() {
      try {
        const count = await getUnreadNotificationCount(session.userId!);
        if (!cancelled) setUnreadCount(count);
      } catch {
        // sessizce geç — bildirim sayacı kritik değil
      }
    }

    refreshUnreadCount();
    const interval = setInterval(refreshUnreadCount, 20000);
    return () => {
      cancelled = true;
      clearInterval(interval);
    };
  }, [isAuthenticated, session.userId]);

  // Dropdown dışına tıklanınca kapansın
  useEffect(() => {
    function handleClickOutside(e: MouseEvent) {
      if (bellRef.current && !bellRef.current.contains(e.target as Node)) {
        setShowNotifications(false);
      }
    }
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  async function handleToggleNotifications() {
    const next = !showNotifications;
    setShowNotifications(next);
    setShowProfileMenu(false);
    if (next && session.userId) {
      try {
        const data = await getNotifications(session.userId);
        setNotifications(data);
      } catch {
        // sessizce geç
      }
    }
  }

  async function handleMarkOneRead(id: number) {
    if (!session.userId) return;
    try {
      await markNotificationAsRead(id, session.userId);
      setNotifications((prev) => prev.map((n) => (n.id === id ? { ...n, isRead: true } : n)));
      setUnreadCount((prev) => Math.max(0, prev - 1));
    } catch {
      // sessizce geç
    }
  }

  async function handleMarkAllRead() {
    if (!session.userId) return;
    try {
      await markAllNotificationsAsRead(session.userId);
      setNotifications((prev) => prev.map((n) => ({ ...n, isRead: true })));
      setUnreadCount(0);
    } catch {
      // sessizce geç
    }
  }

  return (
    <div className="app-shell">
      <header className="app-header">
        <NavLink to="/" className="brand">
          <span className="brand-mark">F</span>
          <div>
            <div className="brand-name">Foyy</div>
            <span className="brand-tag">Finansal Okuryazarlık Yolculuğu</span>
          </div>
        </NavLink>

        <nav className="nav-links">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => "nav-link" + (isActive ? " active" : "")}
              end={item.to === "/"}
            >
              {item.label}
            </NavLink>
          ))}
        </nav>

        <div className="header-right">
          {isAuthenticated ? (
            <>
              <div className="notif-bell-container" ref={bellRef}>
                <button
                  className="notif-bell-btn"
                  onClick={handleToggleNotifications}
                  title="Bildirimler"
                  aria-label="Bildirimler"
                >
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <path
                      d="M12 22c1.1 0 2-.9 2-2h-4c0 1.1.89 2 2 2zm6-6v-5c0-3.07-1.64-5.64-4.5-6.32V4c0-.83-.67-1.5-1.5-1.5s-1.5.67-1.5 1.5v.68C7.63 5.36 6 7.92 6 11v5l-2 2v1h16v-1l-2-2z"
                      fill="currentColor"
                    />
                  </svg>
                  {unreadCount > 0 && (
                    <span className="notif-badge">{unreadCount > 9 ? "9+" : unreadCount}</span>
                  )}
                </button>

                {showNotifications && (
                  <div className="notif-dropdown">
                    <div className="notif-dropdown-head">
                      <strong>Bildirimler</strong>
                      {notifications.some((n) => !n.isRead) && (
                        <button className="notif-mark-all" onClick={handleMarkAllRead}>
                          Tümünü okundu işaretle
                        </button>
                      )}
                    </div>
                    <div className="notif-list">
                      {notifications.length === 0 ? (
                        <p className="notif-empty">Henüz bildirimin yok.</p>
                      ) : (
                        notifications.map((n) => (
                          <button
                            key={n.id}
                            className={"notif-item" + (n.isRead ? "" : " notif-item-unread")}
                            onClick={() => !n.isRead && handleMarkOneRead(n.id)}
                          >
                            <div className="notif-item-title">{n.title}</div>
                            <div className="notif-item-message">{n.message}</div>
                            <div className="notif-item-time">{formatRelativeTime(n.createdAt)}</div>
                          </button>
                        ))
                      )}
                    </div>
                  </div>
                )}
              </div>

              <div className="profile-menu-container">
                <button 
                  className="session-avatar-btn"
                  onClick={() => { setShowProfileMenu(!showProfileMenu); setShowNotifications(false); }}
                  title="Profil Menüsü"
                >
                  <span className="session-avatar">{initials}</span>
                </button>
                
                {showProfileMenu && (
                  <div className="profile-dropdown">
                    {profileMenuItems.map((item) => (
                      <NavLink
                        key={item.to}
                        to={item.to}
                        className="profile-menu-item"
                        onClick={() => setShowProfileMenu(false)}
                      >
                        {item.label}
                      </NavLink>
                    ))}
                    <hr className="profile-menu-divider" />
                    <div className="profile-menu-info">
                      <strong>{session.firstName} {session.lastName}</strong>
                      <small>#{session.userId}</small>
                    </div>
                  </div>
                )}
              </div>
              
              <button className="btn btn-ghost" onClick={handleLogout}>
                Çıkış
              </button>
            </>
          ) : (
            <NavLink to="/giris" className="btn btn-gold">
              Giriş Yap
            </NavLink>
          )}
        </div>
      </header>

      <main className="app-main">
        <Outlet />
      </main>

      <footer className="app-footer">
        Foyy — sanal portföyle borsayı öğrenme oyunu · backend: Spring Boot
      </footer>
    </div>
  );
}
