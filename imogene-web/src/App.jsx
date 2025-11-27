import { useState } from 'react';
import NavBar from "./components/NavBar";
import Sidebar from "./components/Sidebar";
import Canvas from "./components/Canvas";
import GAStatus from "./components/GAStatus";
import GAModal from './components/GAModal';

function App() {
    const [modalOpen, setModalOpen] = useState(false);
    const [sidebarOpen, setSidebarOpen] = useState(true);
    const [image, setImage] = useState(null);
    const [darkMode, setDarkMode] = useState(false);

    return (
        <div className={darkMode ? "dark" : " "} style={{ minHeight: "100vh"}}>
            <NavBar
                darkMode={darkMode}
                setDarkMode={setDarkMode}
                openGAModal={() => setModalOpen(true)}
            />

            <div style={{ padding: "20px" }}>
                <h1>Imogene — Genetic Image Generator</h1>
            </div>

            <div style={{ display: "flex" }}>
                <Sidebar open={sidebarOpen} setOpen={setSidebarOpen} />
                <div style={{ flex: 1, padding: "10px" }}>
                    <Canvas image={image}/>
                </div>
            </div>

            <GAStatus/>
            <GAModal open={modalOpen} onClose={() => setModalOpen(false)} />
        </div>
    );
}

export default App;