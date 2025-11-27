export default function Canvas({ image }) {
    return (
        <div style={{
            width: "100%",
            height: "400px",
            border: "2px dashed gray",
            display: "flex",
            justifyContent: "center",
            alignItems: "center",
            backgroundColor: "#f9f9f9"
        }}>
            {image ? <img src={image} alt="Generated" /> : "Image Viewer"}
        </div>
    );
}
