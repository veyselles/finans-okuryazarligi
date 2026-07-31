import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { registerUser } from "@/api/foyyApi";
import { extractErrorMessage } from "@/api/client";
import Alert from "@/components/Alert";

export default function RegisterPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({
    firstName: "",
    lastName: "",
    birthDate: "",
    username: "",
    email: "",
    password: "",
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);

  function update<K extends keyof typeof form>(key: K, value: string) {
    setForm((f) => ({ ...f, [key]: value }));
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setSuccessMsg(null);
    setLoading(true);
    try {
      const message = await registerUser(form);
      setSuccessMsg(message);
      setTimeout(() => {
        navigate("/giris", { state: { email: form.email, firstName: form.firstName, lastName: form.lastName } });
      }, 900);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="center-page">
      <div style={{ width: "100%", maxWidth: 460 }}>
        <span className="page-eyebrow">Foyy'e Katıl</span>
        <h1 className="page-title">Hesap oluştur</h1>
        <p className="page-subtitle">
          Kayıt olduğunda cüzdanına otomatik olarak <strong className="mono">10.000 ₺</strong>{" "}
          sanal bakiye tanımlanır ve "Acemi" seviyesinden başlarsın.
        </p>

        <div className="ticket">
          <form onSubmit={handleSubmit} className="stack-sm">
            {error && <Alert kind="error">{error}</Alert>}
            {successMsg && <Alert kind="success">{successMsg}</Alert>}

            <div className="field-row">
              <div className="field-group">
                <label htmlFor="firstName">Ad</label>
                <input
                  id="firstName"
                  required
                  value={form.firstName}
                  onChange={(e) => update("firstName", e.target.value)}
                  placeholder="Ada"
                />
              </div>
              <div className="field-group">
                <label htmlFor="lastName">Soyad</label>
                <input
                  id="lastName"
                  required
                  value={form.lastName}
                  onChange={(e) => update("lastName", e.target.value)}
                  placeholder="Yılmaz"
                />
              </div>
            </div>
            <div className="field-group">
              <label htmlFor="username">Kullanıcı adı</label>
              <input
                id="username"
                required
                value={form.username}
                onChange={(e) => update("username", e.target.value)}
                placeholder="foyy_ali"
              />
              <span className="hint">
                Bu isim arkadaşlar seni bulmak için kullanacak. Benzersiz olmalıdır.
              </span>
            </div>

            <div className="field-group">
              <label htmlFor="birthDate">Doğum tarihi</label>
              <input
                id="birthDate"
                type="date"
                required
                value={form.birthDate}
                onChange={(e) => update("birthDate", e.target.value)}
              />
            </div>

            <div className="field-group">
              <label htmlFor="email">E-posta</label>
              <input
                id="email"
                type="email"
                required
                value={form.email}
                onChange={(e) => update("email", e.target.value)}
                placeholder="ada@ornek.com"
              />
            </div>

            <div className="field-group">
              <label htmlFor="password">Şifre</label>
              <input
                id="password"
                type="password"
                required
                minLength={4}
                value={form.password}
                onChange={(e) => update("password", e.target.value)}
                placeholder="••••••••"
              />
              <span className="hint">
                Backend şu an şifreyi düz metin olarak saklıyor — bkz. sayfa altındaki not.
              </span>
            </div>

            <button className="btn btn-gold btn-block" disabled={loading} type="submit">
              {loading ? "Kaydediliyor…" : "Kayıt ol"}
            </button>
          </form>
        </div>

        <p className="text-muted" style={{ fontSize: 13, textAlign: "center" }}>
          Zaten hesabın var mı? <Link to="/giris" style={{ color: "var(--gold-soft)" }}>Giriş yap</Link>
        </p>
      </div>
    </div>
  );
}
