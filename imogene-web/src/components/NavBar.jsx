export default function Navbar({ darkMode, setDarkMode, openGAModal }) {
    return (
        <div style={{ padding: "10px", background: darkMode ? "#333" : "#eee" }}>
            <button onClick={() => setDarkMode(!darkMode)}>
                Toggle Dark Mode
            </button>
            <button onClick={openGAModal} style={{ marginLeft: "10px" }}>
                Start GA
            </button>
        </div>
    );
}