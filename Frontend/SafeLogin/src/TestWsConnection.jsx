import React, { useState, useRef } from "react";
import { Client } from "@stomp/stompjs";

export default function TestWsConnection() {
  const [status, setStatus] = useState("🔌 Nie połączono");
  const [messages, setMessages] = useState([]);
  const clientRef = useRef(null);

  const connectWebSocket = async () => {
    setStatus("⏳ Nawiązywanie połączenia...");

    try {
      console.log("🔑 Pobieram token CSRF...");
      const res = await fetch("http://localhost:8080/csrf-token", {
        credentials: "include", // ✅ pobiera i zapisuje cookies
      });
      const data = await res.json();
      const csrfToken = data.csrfToken;
      console.log("🔑 Token CSRF:", csrfToken);

      const SOCKET_URL = "ws://localhost:8080/ws/websocket";
      const TOPIC = "/topic/public";

      const client = new Client({
        // ❗️NIE używamy brokerURL, tylko własną fabrykę WS z cookies
        webSocketFactory: () => {
          const socket = new WebSocket(SOCKET_URL);
          // ciasteczka są automatycznie dołączane w tej samej domenie
          return socket;
        },
        
        connectHeaders: {
          "X-XSRF-TOKEN": csrfToken, // 🔑 token zgodny z Cookie XSRF-TOKEN
        },

        debug: (str) => console.log("📡 STOMP:", str),
        reconnectDelay: 10000,
        heartbeatIncoming: 10000,
        heartbeatOutgoing: 10000,

        onConnect: (frame) => {
          console.log("✅ Połączono z WebSocket:", frame);
          setStatus("✅ Połączono z WebSocket!");

          // automatyczna subskrypcja przykładowego tematu
          client.subscribe(TOPIC, (message) => {
            console.log("📨 Otrzymano:", message.body);
            setMessages((prev) => [...prev, message.body]);
          });
        },

        onStompError: (frame) => {
          console.error("❌ Błąd STOMP:", frame.headers["message"]);
          console.error("📄 Szczegóły:", frame.body);
          setStatus("❌ Błąd STOMP – sprawdź konsolę.");
        },

        onWebSocketError: (err) => {
          console.error("❌ Błąd WebSocket:", err);
          setStatus("❌ Błąd WebSocket – brak połączenia.");
        },

        onWebSocketClose: (event) => {
          console.warn("⚠️ Połączenie WebSocket zamknięte.", event);
          setStatus("⚠️ Połączenie zamknięte – spróbuj ponownie.");
        },
      });

      clientRef.current = client;
      client.activate(); // 🚀 połącz się
    } catch (err) {
      console.error("❌ Nie udało się pobrać CSRF tokenu:", err);
      setStatus("❌ Nie udało się pobrać tokenu CSRF.");
    }
  };

  const disconnectWebSocket = () => {
    if (clientRef.current) {
      console.log("🔌 Zamykanie połączenia...");
      clientRef.current.deactivate();
      clientRef.current = null;
      setStatus("🔌 Rozłączono");
    }
  };

  return (
    <div
      style={{
        padding: "2rem",
        fontFamily: "monospace",
        color: "#222",
        background: "#f7f7f7",
        borderRadius: "12px",
        width: "600px",
        margin: "2rem auto",
        boxShadow: "0 0 10px rgba(0,0,0,0.1)",
      }}
    >
      <h2>🧪 Test WebSocket (czysty STOMP + WS)</h2>
      <p>
        Status: <strong>{status}</strong>
      </p>

      <div style={{ marginBottom: "1rem" }}>
        <button
          onClick={connectWebSocket}
          style={{
            padding: "0.5rem 1rem",
            marginRight: "1rem",
            cursor: "pointer",
            background: "#4caf50",
            color: "#fff",
            border: "none",
            borderRadius: "6px",
          }}
        >
          🔗 Połącz z WebSocket
        </button>

        <button
          onClick={disconnectWebSocket}
          style={{
            padding: "0.5rem 1rem",
            cursor: "pointer",
            background: "#f44336",
            color: "#fff",
            border: "none",
            borderRadius: "6px",
          }}
        >
          ❌ Rozłącz
        </button>
      </div>

      {messages.length > 0 && (
        <>
          <h3>📨 Otrzymane wiadomości:</h3>
          <ul>
            {messages.map((msg, i) => (
              <li key={i}>{msg}</li>
            ))}
          </ul>
        </>
      )}
    </div>
  );
}
