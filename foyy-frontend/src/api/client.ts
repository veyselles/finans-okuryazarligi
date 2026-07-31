import axios, { AxiosError } from "axios";

export const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

// Attach JWT token from localStorage on each request (if present)
apiClient.interceptors.request.use((config) => {
  try {
    const raw = localStorage.getItem("foyy.session");
    if (!raw) return config;
    const parsed = JSON.parse(raw);
    if (parsed && parsed.token) {
      config.headers = config.headers || {};
      config.headers["Authorization"] = `Bearer ${parsed.token}`;
    }
  } catch (e) {
    // ignore
  }
  return config;
});

// Backend çoğu endpoint'te düz metin (ResponseEntity<String>) döndüğü için
// hata mesajlarını tek tip bir stringe çeviren yardımcı fonksiyon.
export function extractErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const err = error as AxiosError;
    const data = err.response?.data;

    if (typeof data === "string" && data.trim().length > 0) {
      return data;
    }
    if (data && typeof data === "object" && "message" in (data as any)) {
      return String((data as any).message);
    }
    if (err.code === "ERR_NETWORK") {
      return "Backend'e ulaşılamadı. Spring Boot uygulamasının çalıştığından ve CORS ayarının yapıldığından emin ol.";
    }
    return err.message || "Bilinmeyen bir hata oluştu.";
  }
  if (error instanceof Error) return error.message;
  return "Bilinmeyen bir hata oluştu.";
}
