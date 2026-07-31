import React, { ReactNode, CSSProperties } from "react";

type AlertKind = "error" | "success" | "warning" | "info"; // Sende olan tipler

// style ve className özelliklerini ekliyoruz
interface AlertProps {
  kind: AlertKind;
  children: ReactNode;
  style?: CSSProperties;
  className?: string;
}

export default function Alert({ kind, children, style, className }: AlertProps) {
  return (
    <div 
      className={`alert alert-${kind} ${className || ""}`} 
      style={style}
    >
      {children}
    </div>
  );
}