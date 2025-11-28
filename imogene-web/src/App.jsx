import { useState } from 'react';
import NavBar from "./components/NavBar";
import Sidebar from "./components/Sidebar";
import Canvas from "./components/Canvas";
import GAModal from './components/GAModal';
import { startGA, nextGA, stopGA, generateRandomBitmap, generateRandomColor, applyFilter} from "./api";

function App() {
    const [darkMode, setDarkMode] = useState(false);
    const [modalOpen, setModalOpen] = useState(false);
    const [sidebarOpen, setSidebarOpen] = useState(true);
    const [image, setImage] = useState(null);
    const [gaStarted, setGAStarted] = useState(false);
    const [gaStatus, setGAStatus] = useState(null);
    const [canvasSize, setCanvasSize] = useState({width: 512, height: 512});
    const [upscaleFactor, setUpscaleFactor] = useState(1);

    const handleRandomBitmap = async () => {
        const rgb = await generateRandomBitmap();
        if (!rgb) {
            console.error("No RGB data returned");
            return;
        }
        const pngUrl = rgbArrayToPngUrl(rgb);
        setImage(pngUrl);
    };


    const handleRandomColour = async() => {
        const url = await generateRandomColor();
        setImage(url)
    };

    const handleFilter = async(filter) => {
        const url = await applyFilter(filter);
        setImage(url);
    }

    const handleStartGA = async() => {
        const result = await startGA({populationSize: 50, generations: 100})
        setGAStatus(result);
    };

    const handleNextGA = async() => {
        const result = await nextGA();
        setGAStatus(result);
    };

    const handleStopGA = async() => {
        const result = await stopGA();
        setGAStatus(result);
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
            />

            {/* Main content */}
            <div style={{flex:1, display:"flex", overflow:"hidden"}}>

                {/* Sidebar */}
                <Sidebar
                    open={sidebarOpen}
                    generateRandomBitmap={handleRandomBitmap}
                    generateRandomColour={handleRandomColour}
                    applyFilter={handleFilter}
                    style={{width: sidebarOpen ? 250 : 0, flexShrink:0, display:"flex", flexDirection:"column"}}
                />

                {/* Canvas Container */}
                <div style={{flex:1, display:"flex", justifyContent:"center", alignItems:"center", height:"100%", padding:"10px"}}>
                    {image ? (
                        <Canvas
                            image={image}
                            width={canvasSize.width * upscaleFactor}
                            height={canvasSize.height * upscaleFactor}
                            style={{maxWidth:"100%", maxHeight:"100%"}}
                        />
                    ) : (
                        <div style={{color:"#888"}}>No image yet</div>
                    )}
                </div>

            </div>

            {/* GA Modal */}
            {modalOpen && (
                <GAModal
                    open={modalOpen}
                    onClose={() => setModalOpen(false)}
                    onConfirm={(config) => {
                        handleStartGA(config);
                        setModalOpen(false);
                    }}
                />
            )}

        </div>
    );
}

export default App;