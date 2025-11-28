export default function GAModal({ open, onClose }) {
  if (!open) return null;

  return (
    <div style={{
      position: "fixed",
      top: 0, left: 0,
      width: "100vw",
      height: "100vh",
      background: "rgba(0,0,0,0.4)",
      display: "flex",
      justifyContent: "center",
      alignItems: "center"
    }}>
      <div style={{ background: "white", padding: "20px", borderRadius: "8px" }}>
        <h2>Configure Genetic Algorithm</h2>

        <button onClick={onClose}>Close</button>
      </div>
    </div>
  );
}
