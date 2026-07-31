import { useEffect, useState } from "react";
import Marquee from "react-fast-marquee";
import { getInstruments } from "@/api/foyyApi";
import type { InstrumentResponse } from "@/types";

const currencyFormatter = new Intl.NumberFormat("tr-TR", {
  style: "currency",
  currency: "TRY",
});

export default function MarketTicker() {
  const [instruments, setInstruments] = useState<InstrumentResponse[]>([]);

  useEffect(() => {
    getInstruments()
      .then(setInstruments)
      .catch((err) => console.error("Ticker verisi çekilemedi:", err));
  }, []);

  if (instruments.length === 0) return null;

  return (
    <div style={{ 
      backgroundColor: "#0d1117", 
      color: "white", 
      padding: "10px 0", 
      borderBottom: "1px solid #30363d",
      marginBottom: "24px"
    }}>
      <Marquee speed={50} gradient={false} pauseOnHover={true}>
        {instruments.map((inst) => (
          <div key={inst.id} style={{ display: "flex", alignItems: "center", gap: "8px", margin: "0 30px" }}>
            <span style={{ fontWeight: "bold", fontSize: "15px", letterSpacing: "0.5px" }}>{inst.symbol}</span>
            <span style={{ color: "var(--gold-soft, #f8c56d)", fontWeight: "500" }}>
              {currencyFormatter.format(inst.currentPrice)}
            </span>
          </div>
        ))}
      </Marquee>
    </div>
  );
}