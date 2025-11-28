import React from "react";

export default function NavBar({
                                   darkMode,
                                   setDarkMode,
                                   openGAModal,
                                   save,
                                   load,
                                   undo,
                                   redo,
                                   gaStarted,
                                   handleNextGA,
                                   handleStopGA
                               }) {
    return (
        <div
            style={{
                position: "sticky",
                top: 0,
                left: 0,
                right: 0,
                height: 60,
                backgroundColor: darkMode ? "#222" : "#f5f5f5",
                color: darkMode ? "#fff" : "#000",
                display: "flex",
                alignItems: "center",
                justifyContent: "space-between",
                padding: "0 20px",
                boxShadow: "0 2px 4px rgba(0,0,0,0.1)",
                boxSizing: "border-box",
                zIndex: 10
            }}
        >
            <div style={{ display: "flex", gap: "10px", alignItems: "center" }}>
                <button onClick={() => setDarkMode(!darkMode)}>
                    {darkMode ? "Light Mode" : "Dark Mode"}
                </button>
                {!gaStarted && <button onClick={openGAModal}>Start GA</button>}
                {gaStarted && <button onClick={handleNextGA}>Next Generation</button>}
                {gaStarted && <button onClick={handleStopGA}>Stop GA</button>}
                <button onClick={save}>Save</button>
                <button onClick={load}>Load</button>
                <button onClick={undo}>Undo</button>
                <button onClick={redo}>Redo</button>
            </div>
        </div>
    );
}