# =========================================================================
# Stage 1: Build the React 19 Application
# =========================================================================
FROM node:20-alpine AS builder

WORKDIR /app

# Copy package descriptors first for Docker layer caching
COPY package.json package-lock.json* ./

# Install npm dependencies
RUN npm install

# Copy application sources
COPY . .

# Build production bundle to /app/dist
RUN npm run build

# =========================================================================
# Stage 2: Serve Production Assets with Nginx
# =========================================================================
FROM nginx:alpine

# Copy custom Nginx configuration
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copy compiled static files from builder stage
COPY --from=builder /app/dist /usr/share/nginx/html

# Expose HTTP port
EXPOSE 80

# Start Nginx
CMD ["nginx", "-g", "daemon off;"]
