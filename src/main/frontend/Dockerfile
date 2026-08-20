# ==========================================
# Multi-Stage Dockerfile for React Frontend
# ==========================================

# Stage 1: Build Production Bundle
FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

# Stage 2: Serve with Nginx Alpine
FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html

# Custom Nginx configuration for SPA routing & API reverse-proxying
RUN echo 'server {' \
         '  listen 80;' \
         '  location / {' \
         '    root /usr/share/nginx/html;' \
         '    index index.html index.htm;' \
         '    try_files $uri $uri/ /index.html;' \
         '  }' \
         '}' > /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
