export default function Sidebar({ open, setOpen }) {
    return (
        <div style={{
            width: open ? "200px" : "50px",
            background: "#ddd",
            height: "400px"
        }}>
            Sidebar
        </div>
    );
}