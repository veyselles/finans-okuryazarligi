import { createContext, useContext, useEffect, useState, type ReactNode } from "react";
import type { LocalSession } from "@/types";

const STORAGE_KEY = "foyy.session";

const emptySession: LocalSession = {
  userId: null,
  email: "",
  username: undefined,
  firstName: "",
  lastName: "",
  token: null,
};

interface SessionContextValue {
  session: LocalSession;
  isAuthenticated: boolean;
  setSession: (session: LocalSession) => void;
  clearSession: () => void;
}

const SessionContext = createContext<SessionContextValue | undefined>(undefined);

function readStoredSession(): LocalSession {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return emptySession;
    const parsed = JSON.parse(raw);
    return { ...emptySession, ...parsed };
  } catch {
    return emptySession;
  }
}

export function SessionProvider({ children }: { children: ReactNode }) {
  const [session, setSessionState] = useState<LocalSession>(readStoredSession);

  useEffect(() => {
    // Persist session including token to localStorage for apiClient to read
    localStorage.setItem(STORAGE_KEY, JSON.stringify(session));
  }, [session]);

  const setSession = (next: LocalSession) => setSessionState(next);
  const clearSession = () => setSessionState(emptySession);

  return (
    <SessionContext.Provider
      value={{
        session,
        isAuthenticated: session.userId !== null,
        setSession,
        clearSession,
      }}
    >
      {children}
    </SessionContext.Provider>
  );
}

export function useSession(): SessionContextValue {
  const ctx = useContext(SessionContext);
  if (!ctx) throw new Error("useSession, SessionProvider içinde kullanılmalı");
  return ctx;
}
