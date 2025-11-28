import React from "react";

export default function Sidebar({
                                    open,
                                    generateRandomBitmap,
                                    generateRandomColour,
                                    applyFilter,
                                    applySpectrumProjection
                                }) {
    if (!open) return null; // hide sidebar if not open

    return (
        <div
            style={{
                width: 250,
                padding: "10px",
                backgroundColor: "#f5f5f5",
                display: "flex",
                flexDirection: "column",
                gap: "10px",
                overflowY: "auto",
                borderRight: "1px solid #ccc"
            }}
        >
            <h3>Generation</h3>
            <button onClick={generateRandomBitmap}>Random Bitmap</button>
            <button onClick={generateRandomColour}>Random Color</button>

            <h3>Filters</h3>
            <button onClick={() => applyFilter("grayscale")}>Grayscale</button>
            <button onClick={() => applyFilter("invert")}>Invert</button>
            <button onClick={() => applyFilter("smoothsoft")}>Smooth Soft</button>
            <button onClick={() => applyFilter("smoothmedium")}>Smooth Medium</button>
            <button onClick={() => applyFilter("smoothhard")}>Smooth Hard</button>
            <button onClick={() => applyFilter("redrebalance")}>Red Rebalance</button>
            <button onClick={() => applyFilter("greenrebalance")}>Green Rebalance</button>
            <button onClick={() => applyFilter("bluerebalance")}>Blue Rebalance</button>

            <h3>Spectrum Projections</h3>
            <button onClick={() => applyFilter("redontogreen")}>Red onto Green</button>
            <button onClick={() => applyFilter("greenontoblue")}>Green onto Blue</button>
            <button onClick={() => applyFilter("blueontored")}>Blue onto Red</button>
            <button onClick={() => applyFilter("hueontosaturation")}>Hue → Saturation</button>
            <button onClick={() => applyFilter("saturationontolightness")}>Saturation → Lightness</button>
            <button onClick={() => applyFilter("lightnessontohue")}>Lightness → Hue</button>
        </div>
    );
}
