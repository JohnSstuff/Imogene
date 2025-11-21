import { useState } from 'react';
import GAModal from './components/GAModal';

function App() {
    const [modalOpen, setModalOpen] = useState(false);

    return (
        <div style={{ padding: "20px" }}>
            <h1>Imogene — Genetic Image Generator</h1>

            <button onClick={() => setModalOpen(true)}>
                Start GA
            </button>

            <GAModal open={modalOpen} onClose={() => setModalOpen(false)} />
        </div>
    );
}

export default App;