import { useState, useRef } from 'react';
import NavBar from "./components/NavBar";
import Sidebar from "./components/Sidebar";
import Canvas from "./components/Canvas";
import GAModal from './components/GAModal';
import GARunModal from './components/GARunModal';
import { startGA, nextGA, stopGA, generateRandomBitmap, generateRandomColour, applyFilter, rgbArrayToPngUrl} from "./api";

function App() {
    const [darkMode, setDarkMode] = useState(false);
    const [modalOpen, setModalOpen] = useState(false);
    const [runModalOpen, setRunModalOpen] = useState(false);
    const [sidebarOpen, setSidebarOpen] = useState(true);
    const [image, setImage] = useState(null);
    const [gaRunning, setGARunning] = useState(false);
    const [gaStatus, setGAStatus] = useState(null);
    const [canvasSize, setCanvasSize] = useState({width: 600, height: 600});
    const [upscaleFactor, setUpscaleFactor] = useState(1);
    const [currentRgb, setCurrentRgb] = useState(null);
    const [sessionId, setSessionId] = useState(null);
    const [currentGeneration, setCurrentGeneration] = useState(0);
    const [maxGenerations, setMaxGenerations] = useState(0);
    const [gaConfig, setGAConfig] = useState(null);
    const gaRunningRef = useRef(false);

    const handleRandomBitmap = async () => {
        console.log("Generating random bitmap...");
        const rgb = await generateRandomBitmap();
        if (!rgb) {
            console.error("No RGB data returned");
            return;
        }
        console.log("Generated random bitmap:", rgb.length, "x", rgb[0].length);
        setCurrentRgb(rgb);
        const pngUrl = rgbArrayToPngUrl(rgb);
        setImage(pngUrl);
        console.log("currentRgb state updated");
    };


    const handleRandomColour = async() => {
        console.log("Generating random colour...");
        const rgb = await generateRandomColour();
        if (!rgb) {
            console.error("No RGB data returned from generateRandomColour");
            return;
        }
        console.log("Generated random colour:", rgb.length, "x", rgb[0].length);
        setCurrentRgb(rgb);
        const pngUrl = rgbArrayToPngUrl(rgb);
        setImage(pngUrl);
        console.log("currentRgb state updated");
    };

    const handleFilter = async(filter) => {
        console.log("handleFilter called with:", filter, "currentRgb is:", currentRgb ? "set" : "null");
        if (!currentRgb) {
            console.error("No image to filter - currentRgb is null");
            return;
        }
        console.log("Applying filter:", filter, "to image with dimensions:", currentRgb.length, "x", currentRgb[0].length);
        try {
            const res = await fetch(`http://localhost:8083/gen/api/filter/${filter}`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ image: currentRgb })
            });
            if (!res.ok) {
                const errorText = await res.text();
                console.error("Filter request failed:", res.status, errorText);
                return;
            }
            const data = await res.json();
            console.log("Filter response data:", data);
            const rgb = data.rgb || data.image;
            if (!rgb) {
                console.error("No rgb/image data in response:", data);
                return;
            }
            setCurrentRgb(rgb);
            const pngUrl = rgbArrayToPngUrl(rgb);
            setImage(pngUrl);
            console.log("Filter applied successfully");
        } catch (error) {
            console.error("Error applying filter:", error);
        }
    };

    const handleBeginGA = async(config) => {
        setGAConfig(config);
        const result = await startGA(config);
        setSessionId(result.sessionID);
        setCurrentGeneration(0);
        setModalOpen(false);
        setRunModalOpen(true);
    };

    const handleRunGA = async(generations) => {
        if (!sessionId) return;
        setMaxGenerations(generations);
        setGARunning(true);
        gaRunningRef.current = true;
        runGenerations(sessionId, generations);
    };

    const runGenerations = async(sid, totalGens) => {
        for (let i = 0; i < totalGens; i++) {
            if (!gaRunningRef.current) break; // Check if halted

            const result = await nextGA(sid);
            if (result.image) {
                setCurrentRgb(result.image);
                const pngUrl = rgbArrayToPngUrl(result.image);
                setImage(pngUrl);
                setCurrentGeneration(i + 1);
            }

            // Small delay between generations
            if (i < totalGens - 1) {
                await new Promise(resolve => setTimeout(resolve, 500));
            }
        }
        gaRunningRef.current = false;
        setGARunning(false);
    };

    const handleHaltGA = () => {
        gaRunningRef.current = false;
        setGARunning(false);
    };

    const handleResetGA = async() => {
        gaRunningRef.current = false;
        setGARunning(false);
        if (sessionId) {
            await stopGA(sessionId);
        }
        if (gaConfig) {
            const result = await startGA(gaConfig);
            setSessionId(result.sessionID);
        }
        setCurrentGeneration(0);
        setImage(null);
        setCurrentRgb(null);
    };

    const handleCloseRunModal = async() => {
        gaRunningRef.current = false;
        setGARunning(false);
        if (sessionId) {
            await stopGA(sessionId);
        }
        setRunModalOpen(false);
        setSessionId(null);
        setCurrentGeneration(0);
        setMaxGenerations(0);
    };

    return (
        <div className={darkMode ? "dark" : ""} style={{height: "100vh", display: "flex", flexDirection: "column"}}>

            {/* NavBar */}
            <NavBar
                darkMode={darkMode}
                setDarkMode={setDarkMode}
                openGAModal={() => setModalOpen(true)}
                save={() => {}}
                load={() => {}}
                undo={() => {}}
                redo={() => {}}
                gaStarted={runModalOpen}
                handleNextGA={() => {}}
                handleStopGA={() => {}}
            />

            {/* Main content */}
            <div style={{flex:1, display:"flex", overflow:"auto"}}>

                {/* Sidebar */}
                <Sidebar
                    open={sidebarOpen}
                    generateRandomBitmap={handleRandomBitmap}
                    generateRandomColour={handleRandomColour}
                    applyFilter={handleFilter}
                    style={{width: sidebarOpen ? 250 : 0, flexShrink:0, display:"flex", flexDirection:"column"}}
                />

                {/* Canvas Container */}
                <div style={{flex:1, display:"flex", flexDirection:"column", justifyContent:"center", alignItems:"center", height:"100%", padding:"10px", overflow: "auto", marginRight: runModalOpen ? "350px" : "0", transition: "margin-right 0.3s"}}>
                    {image ? (
                        <Canvas
                            image={image}
                            width={canvasSize.width * upscaleFactor}
                            height={canvasSize.height * upscaleFactor}
                        />
                    ) : (
                        <div style={{color:"#888"}}>No image yet</div>
                    )}
                </div>

            </div>

            {/* GA Config Modal */}
            {modalOpen && (
                <GAModal
                    open={modalOpen}
                    onClose={() => setModalOpen(false)}
                    onConfirm={(config) => handleBeginGA(config)}
                />
            )}

            {/* GA Run Modal */}
            {runModalOpen && (
                <GARunModal
                    open={runModalOpen}
                    onClose={handleCloseRunModal}
                    onRun={handleRunGA}
                    onHalt={handleHaltGA}
                    onReset={handleResetGA}
                    running={gaRunning}
                    currentGeneration={currentGeneration}
                    maxGenerations={maxGenerations}
                />
            )}

        </div>
    );
}

export default App;