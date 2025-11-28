// src/api.js

// ----- GA API -----
export const startGA = async (config = {}) => {
    const payload = {
        height: 200,
        width: 200,
        populationSize: config.populationSize || 50,
        elite: config.elite || 2,
        regeneration: config.reGeneration || 5,
        generationFunction: config.generationFunction || "Random Pixels",
        fitnessFunction: config.fitnessFunction || "Checkerboard",
        selectionFunction: config.selectionFunction || "Roulette Wheel",
        crossoverFunction: config.crossoverFunction || "Pixelwise RGB",
        mutationFunction: config.mutationFunction || "Random Pixels Randomization"
    };

    console.log("Starting GA with payload:", payload);
    const res = await fetch("http://localhost:8082/ga/api/start", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
    });

    if (!res.ok) {
        console.error("GA start failed:", res.status, await res.text());
        throw new Error(`GA start failed with status ${res.status}`);
    }

    const data = await res.json();
    console.log("GA start response:", data);
    return data;
};

export const nextGA = async (sessionId) => {
    const res = await fetch("http://localhost:8082/ga/api/next", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ sessionID: sessionId }),
    });
    return res.json();
};

export const stopGA = async (sessionId) => {
    const res = await fetch("http://localhost:8082/ga/api/stop", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ sessionID: sessionId }),
    });
    return res.json();
};

// ----- Gen API -----

export function rgbArrayToPngUrl(rgb) {
    if (!rgb) return null;

    const height = rgb.length;
    const width = rgb[0].length;

    const canvas = document.createElement("canvas");
    canvas.width = width;
    canvas.height = height;

    const ctx = canvas.getContext("2d");
    const img = ctx.createImageData(width, height);

    let i = 0;
    for (let y = 0; y < height; y++) {
        for (let x = 0; x < width; x++) {
            const [r, g, b] = rgb[y][x];
            img.data[i++] = r;
            img.data[i++] = g;
            img.data[i++] = b;
            img.data[i++] = 255; // alpha
        }
    }

    ctx.putImageData(img, 0, 0);
    return canvas.toDataURL();
}
export async function generateRandomBitmap() {
    const res = await fetch("http://localhost:8083/gen/api/generate/randomBitmap?height=200&width=200");

    if (!res.ok) {
        console.error("Random bitmap failed:", res.status);
        return null;
    }

    const data = await res.json();
    return data.rgb || data.image || null;
}

export const generateRandomColour = async () => {
    const res = await fetch("http://localhost:8083/gen/api/generate/randomColour?height=200&width=200");

    if (!res.ok) {
        console.error("Random colour failed:", res.status);
        return null;
    }

    const data = await res.json();
    return data.rgb || data.image || null;
};


// Filters
export const applyFilter = async (filter) => {
    const res = await fetch(`http://localhost:8083/gen/api/filter/${filter}`);
    const blob = await res.blob();
    return URL.createObjectURL(blob);
};