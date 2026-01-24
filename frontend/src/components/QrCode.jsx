import React, { useEffect, useState } from "react";
import QRCode from "qrcode";

export default function QrCode({ text }) {
  const [dataUrl, setDataUrl] = useState("");

  useEffect(() => {
    if (!text) {
      setDataUrl("");
      return;
    }
    let isMounted = true;
    QRCode.toDataURL(text, { width: 180, margin: 1, color: { dark: "#0b1f2a", light: "#ffffff" } })
      .then((url) => {
        if (isMounted) {
          setDataUrl(url);
        }
      })
      .catch(() => {
        if (isMounted) {
          setDataUrl("");
        }
      });
    return () => {
      isMounted = false;
    };
  }, [text]);

  if (!text) {
    return <div className="qr-placeholder">QR will appear here.</div>;
  }

  return (
    <div className="qr-box">
      {dataUrl ? <img src={dataUrl} alt="QR code" /> : <p>Generating QR...</p>}
    </div>
  );
}
