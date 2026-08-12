# Stage 1: Build the React + TypeScript app
FROM node:18-alpine AS build

WORKDIR /app

# Copy dependency descriptors first — Docker caches this layer until package*.json changes
COPY package*.json ./

# Install dependencies (ci = clean, reproducible, uses lockfile)
RUN npm ci

# Copy source and build for production
COPY . .
RUN npm run build

# ── Stage 2: Serve with Nginx ─────────────────────────────────────────────────
FROM nginx:1.27-alpine

# Remove default Nginx config
RUN rm /etc/nginx/conf.d/default.conf

# Add our custom config (SPA fallback + /api reverse proxy)
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copy built assets from the build stage
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
