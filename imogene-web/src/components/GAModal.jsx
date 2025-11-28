import React, { useState } from "react";

export default function GAModal({ open, onClose, onConfirm }) {
  if (!open) return null;

  const [populationSize, setPopulationSize] = useState(50);
  const [elite, setElite] = useState(2);
  const [reGeneration, setReGeneration] = useState(5);

  const [generationFunction, setGenerationFunction] = useState("Random Pixels");
  const [fitnessFunction, setFitnessFunction] = useState("Checkerboard");
  const [selectionFunction, setSelectionFunction] = useState("Roulette Wheel");
  const [crossoverFunction, setCrossoverFunction] = useState("Pixelwise RGB");
  const [mutationFunction, setMutationFunction] = useState("Random Pixels Randomization");

  return (
    <div
      style={{
        position: "fixed",
        top: 0, left: 0, right: 0, bottom: 0,
        background: "rgba(0,0,0,0.6)",
        display: "flex",
        justifyContent: "center",
        alignItems: "center",
        zIndex: 1000
      }}
    >
      <div
        style={{
          background: "#fff",
          padding: "25px",
          borderRadius: "10px",
          width: "450px",
          display: "flex",
          flexDirection: "column",
          gap: "15px"
        }}
      >
        <h2>Configure Genetic Algorithm</h2>

        {/* Population Size */}
        <label>
          Population Size:
          <input
            type="number"
            min={1}
            value={populationSize}
            onChange={(e) => setPopulationSize(Number(e.target.value))}
            style={{ width: "100%" }}
          />
        </label>

        {/* Elite */}
        <label>
          Elite Count:
          <input
            type="number"
            min={0}
            value={elite}
            onChange={(e) => setElite(Number(e.target.value))}
            style={{ width: "100%" }}
          />
        </label>

        {/* Re-Generation */}
        <label>
          Re-Generation Count:
          <input
            type="number"
            min={0}
            value={reGeneration}
            onChange={(e) => setReGeneration(Number(e.target.value))}
            style={{ width: "100%" }}
          />
        </label>

        {/* Generation Function */}
        <label>
          Generation Function:
          <select
            value={generationFunction}
            onChange={(e) => setGenerationFunction(e.target.value)}
            style={{ width: "100%" }}
          >
            <option value="Random Pixels">Random Pixels</option>
            <option value="Random Colour">Random Colour</option>
          </select>
        </label>

        {/* Fitness Function */}
        <label>
          Fitness Function:
          <select
            value={fitnessFunction}
            onChange={(e) => setFitnessFunction(e.target.value)}
            style={{ width: "100%" }}
          >
            <option value="Checkerboard">Checkerboard</option>
            <option value="Simple image likeness">Simple Image Likeness</option>
            <option value="Strong image likeness">Strong Image Likeness</option>
            <option value="Hue-only image likeness">Hue-Only Image Likeness</option>
            <option value="Lightness-only image likeness">Lightness-Only Image Likeness</option>
          </select>
        </label>

        {/* Selection Function */}
        <label>
          Selection Function:
          <select
            value={selectionFunction}
            onChange={(e) => setSelectionFunction(e.target.value)}
            style={{ width: "100%" }}
          >
            <option value="Roulette Wheel">Roulette Wheel</option>
            <option value="Tournament">Tournament</option>
          </select>
        </label>

        {/* Crossover Function */}
        <label>
          Crossover Function:
          <select
            value={crossoverFunction}
            onChange={(e) => setCrossoverFunction(e.target.value)}
            style={{ width: "100%" }}
          >
            <option value="Pixelwise RGB">Pixelwise RGB</option>
            <option value="Pixelwise HSL">Pixelwise HSL</option>
            <option value="Strong Pixelwise">Strong Pixelwise</option>
          </select>
        </label>

        {/* Mutation Function */}
        <label>
          Mutation Function:
          <select
            value={mutationFunction}
            onChange={(e) => setMutationFunction(e.target.value)}
            style={{ width: "100%" }}
          >
            <option value="Random Pixels Randomization">
              Random Pixels Randomization
            </option>
            <option value="Random Pixels Adjustment">
              Random Pixels Adjustment
            </option>
            <option value="Strong pixel adjustments">
              Strong Pixel Adjustments
            </option>
          </select>
        </label>

        {/* Buttons */}
        <div style={{ display: "flex", justifyContent: "flex-end", gap: "10px" }}>
          <button onClick={onClose}>Cancel</button>

          <button
            onClick={() =>
              onConfirm({
                populationSize,
                elite,
                reGeneration,
                generationFunction,
                fitnessFunction,
                selectionFunction,
                crossoverFunction,
                mutationFunction
              })
            }
          >
            Begin GA
          </button>
        </div>
      </div>
    </div>
  );
}