# --- STAGE 1: Build Environment ---
# Use a lightweight Node image for building the application.
FROM node:20-alpine AS builder

# Set the working directory inside the container
WORKDIR /app

# Copy dependency files first to leverage Docker layer caching
COPY package.json package-lock.json ./

# Install dependencies
RUN npm ci

# Copy the rest of the application source code
COPY . .

# Build the React application for production.
# This command runs 'vite build' and outputs files to the 'dist' folder.
RUN npm run build

# --- STAGE 2: Production Environment (Serve Static Files) ---
# Use a highly lightweight Nginx image to serve the static files.
FROM nginx:1.25-alpine AS production

# Copy the built files from the 'builder' stage to Nginx's web root.
# Vite's output directory is typically 'dist'.
COPY --from=builder /app/dist /usr/share/nginx/html

# Optional: Copy a custom Nginx configuration if you need specific routing
# (e.g., handling client-side routing fallback to index.html)
# If you need this, create 'imogene-frontend/nginx.conf' and uncomment the line below:
# COPY ./nginx.conf /etc/nginx/conf.d/default.conf

# Expose the default HTTP port
EXPOSE 80

# The default command for the nginx:alpine image already starts Nginx in the foreground.
# CMD ["nginx", "-g", "daemon off;"]