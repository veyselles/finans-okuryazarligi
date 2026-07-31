import { Navigate } from "react-router-dom";
import { useSession } from "@/context/SessionContext";
import type { ReactNode } from "react";

export default function RequireSession({ children }: { children: ReactNode }) {
  const { isAuthenticated } = useSession();
  if (!isAuthenticated) {
    return <Navigate to="/giris" replace />;
  }
  return <>{children}</>;
}
