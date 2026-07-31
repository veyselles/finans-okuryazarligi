import { useState, type FormEvent } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { useSession } from "@/context/SessionContext";
import { loginUser } from "@/api/foyyApi";
import { extractErrorMessage } from "@/api/client";
import Alert from "@/components/Alert";

interface NavState {
  email?: string;
}

export default function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const navState = (location.state as NavState) ?? {};
  const { setSession } = useSession();

  const [email, setEmail] = useState(navState.email ?? "");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const response = await loginUser({ email, password });
      setSession({
        userId: response.id,
        email: response.email,
        username: response.username,
        firstName: response.firstName,
        lastName: response.lastName,
        token: response.token ?? null,
      });
      navigate("/");
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="center-page">
      <div style={{ width: "100%", maxWidth: 420 }}>
        <span className="page-eyebrow">Oturum Aç</span>
        <h1 className="page-title">Giriş yap</h1>
        <p className="page-subtitle">
          E-posta ve şifreni backend'deki <code className="inline">POST /api/users/login</code> uç noktası
          doğrular.
        </p>

        <div className="ticket">
          <div className="ticket-head">
            <div>
              <h2 className="ticket-title">Giriş</h2>
              <p className="ticket-desc">Kayıtlı hesabınla devam et</p>
            </div>
            <span className="ticket-id">POST /api/users/login</span>
          </div>

          <form onSubmit={handleSubmit} className="stack-sm">
            {error && <Alert kind="error">{error}</Alert>}

            <div className="field-group">
              <label htmlFor="email">E-posta</label>
              <input
                id="email"
                type="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="ada@ornek.com"
              />
            </div>

            <div className="field-group">
              <label htmlFor="password">Şifre</label>
              <input
                id="password"
                type="password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="••••••••"
              />
            </div>

            <button className="btn btn-gold btn-block" disabled={loading} type="submit">
              {loading ? "Giriş yapılıyor…" : "Giriş yap"}
            </button>
          </form>
        </div>

        <p className="text-muted" style={{ fontSize: 13, textAlign: "center" }}>
          Hesabın yok mu? <Link to="/kayit" style={{ color: "var(--gold-soft)" }}>Kayıt ol</Link>
        </p>

        <Alert kind="info">
          Not: Bu giriş, kimliği doğruluyor ama bir JWT/oturum token'ı üretmiyor (backend'de henüz yok).
          Girişten sonra tarayıcıda tutulan <code className="inline">userId</code>, sonraki isteklerde
          doğrudan gönderiliyor. Prod öncesi JWT eklenmesi önerilir (bkz. proje README'si).
        </Alert>
      </div>
    </div>
  );
}
