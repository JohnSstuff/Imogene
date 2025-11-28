import { useRef, useEffect } from "react";

export default function Canvas({ image, width, height }) {
    const canvasRef = useRef(null);

    useEffect(() => {
        if (!image) return;

        if (typeof image === 'string') {
            // If image is a URL, we don't need to draw on canvas
            return;
        }

        if (Array.isArray(image)) {
            const height = image.length;
            const width = image[0].length;

            const canvas = canvasRef.current;
            const ctx = canvas.getContext("2d");

            canvas.width = width;
            canvas.height = height;

            const imageData = ctx.createImageData(width, height);

            let idx = 0;
            for (let y = 0; y < height; y++) {
                for (let x = 0; x < width; x++) {
                    const [r, g, b] = image[y][x];
                    imageData.data[idx++] = r;
                    imageData.data[idx++] = g;
                    imageData.data[idx++] = b;
                    imageData.data[idx++] = 255;
                }
            }

            ctx.putImageData(imageData, 0, 0);
        }
    }, [image]);

    if (typeof image === 'string') {
        return (
            <img
                src={image}
                style={{
                    border: "2px dashed gray",
                    backgroundColor: "#f9f9f9",
                    width: width || 'auto',
                    height: height || 'auto'
                }}
                alt="Generated"
            />
        );
    }

    return (
        <canvas
            ref={canvasRef}
            style={{
                border: "2px dashed gray",
                backgroundColor: "#f9f9f9"
            }}
        />
    );
}