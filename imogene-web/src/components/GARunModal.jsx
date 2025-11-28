import React, { useState } from "react";

export default function GARunModal({ open, onClose, onRun, onHalt, onReset, running, currentGeneration, maxGenerations }) {
    if (!open) return null;

    const [generations, setGenerations] = useState(10);

    return (
        <div
            style={{
                position: "fixed",
                top: 60,
                right: 0,
                bottom: 0,
                width: "350px",
                background: "#f5f5f5",
                borderLeft: "1px solid #ddd",
                zIndex: 100,
                padding: "20px",
                overflowY: "auto",
                boxShadow: "-2px 0 4px rgba(0,0,0,0.1)"
            }}
        >
            <div
                style={{
                    display: "flex",
                    flexDirection: "column",
                    gap: "15px"
                }}
            >
                <h2>Genetic Algorithm Runner</h2>

                {/* Generation Counter */}
                <div style={{
                    padding: "10px",
                    background: "#fff",
                    border: "1px solid #ddd",
                    borderRadius: "5px",
                    textAlign: "center",
                    fontSize: "18px",
                    fontWeight: "bold"
                }}>
                    Generation: {currentGeneration} / {maxGenerations}
                </div>

                {/* Generations Input */}
                <label>
                    Generations:
                    <input
                        type="number"
                        min={1}
                        value={generations}
                        onChange={(e) => setGenerations(Number(e.target.value))}
                        style={{ width: "100%", marginTop: "5px" }}
                        disabled={running}
                    />
                </label>

                {/* Control Buttons */}
                <div style={{ display: "flex", flexDirection: "column", gap: "10px" }}>
                    <button
                        onClick={() => onRun(generations)}
                        disabled={running}
                        style={{
                            padding: "10px",
                            backgroundColor: running ? "#e0e0e0" : "#fff",
                            color: running ? "#999" : "#000",
                            border: "1px solid #ddd",
                            borderRadius: "4px",
                            cursor: running ? "not-allowed" : "pointer",
                            fontWeight: running ? "normal" : "500"
                        }}
                    >
                        Run
                    </button>

                    <button
                        onClick={onHalt}
                        disabled={!running}
                        style={{
                            padding: "10px",
                            backgroundColor: !running ? "#e0e0e0" : "#fff",
                            color: !running ? "#999" : "#000",
                            border: "1px solid #ddd",
                            borderRadius: "4px",
                            cursor: !running ? "not-allowed" : "pointer",
                            fontWeight: !running ? "normal" : "500"
                        }}
                    >
                        Halt
                    </button>

                    <button
                        onClick={onReset}
                        style={{
                            padding: "10px",
                            backgroundColor: "#fff",
                            color: "#000",
                            border: "1px solid #ddd",
                            borderRadius: "4px",
                            cursor: "pointer",
                            fontWeight: "500"
                        }}
                    >
                        Reset
                    </button>

                    <button
                        onClick={onClose}
                        style={{
                            padding: "10px",
                            backgroundColor: "#fff",
                            color: "#000",
                            border: "1px solid #ddd",
                            borderRadius: "4px",
                            cursor: "pointer",
                            fontWeight: "500"
                        }}
                    >
                        Close
                    </button>
                </div>
            </div>
        </div>
    );
}