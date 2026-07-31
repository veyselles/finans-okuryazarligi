import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import { SessionProvider } from "@/context/SessionContext";
import Layout from "@/components/Layout";
import RequireSession from "@/components/RequireSession";

// Sayfalar
import HomePage from "@/pages/HomePage";
import RegisterPage from "@/pages/RegisterPage";
import LoginPage from "@/pages/LoginPage";
import DashboardPage from "@/pages/DashboardPage";
import TradePage from "@/pages/TradePage";
import ChallengesPage from "@/pages/ChallengesPage";
import TransactionsPage from "@/pages/TransactionsPage";
import MarketAdminPage from "@/pages/MarketAdminPage";
import InstrumentDetailPage from "@/pages/InstrumentDetailPage";
import ProfilePage from "@/pages/ProfilePage";
import QuizPage from "@/pages/QuizPage";
import FriendsPage from "@/pages/FriendsPage";
import FavoritesPage from "@/pages/FavoritesPage";
import LimitOrdersPage from "@/pages/LimitOrdersPage";

export default function App() {
  return (
    <SessionProvider>
      <BrowserRouter>
        <Routes>
          <Route element={<Layout />}>
            {/* HERKESE AÇIK VİTRİN SAYFASI */}
            <Route path="/" element={<HomePage />} />
            
            <Route path="/giris" element={<LoginPage />} />
            <Route path="/kayit" element={<RegisterPage />} />

            {/* SADECE GİRİŞ YAPANLAR İÇİN */}
            <Route path="/panel" element={<RequireSession><DashboardPage /></RequireSession>} />
            <Route path="/al-sat" element={<RequireSession><TradePage /></RequireSession>} />
            <Route path="/hisse/:id" element={<InstrumentDetailPage />} />
            <Route path="/profil" element={<RequireSession><ProfilePage /></RequireSession>} />
            <Route path="/profil/:userId" element={<RequireSession><ProfilePage /></RequireSession>} />
            <Route path="/quiz" element={<RequireSession><QuizPage /></RequireSession>} />
            <Route path="/gorevler" element={<RequireSession><ChallengesPage /></RequireSession>} />
            <Route path="/islemler" element={<RequireSession><TransactionsPage /></RequireSession>} />
            <Route path="/friends" element={<RequireSession><FriendsPage /></RequireSession>} />
            <Route path="/favorites" element={<RequireSession><FavoritesPage /></RequireSession>} />
            <Route path="/limit-emirler" element={<RequireSession><LimitOrdersPage /></RequireSession>} />
            <Route path="/admin" element={<RequireSession><MarketAdminPage /></RequireSession>} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </SessionProvider>
  );
}