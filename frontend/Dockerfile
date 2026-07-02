# ============================================================================
#  Dockerfile del frontend (React + Vite). Build multi-stage:
#   1) compila el sitio estático con Node.
#   2) lo sirve con nginx.
#  La URL del backend se hornea en build: VITE_API_URL (arg).
# ============================================================================

# ---------- Etapa 1: build ----------
FROM node:22-alpine AS build
WORKDIR /app
COPY package*.json ./
# legacy-peer-deps: resuelve el conflicto de peers vite/plugin-react.
RUN npm install --legacy-peer-deps
COPY . .
# La URL del backend se define en build (el front la usa desde el navegador).
ARG VITE_API_URL=http://localhost:8080/api/v1
ENV VITE_API_URL=$VITE_API_URL
RUN npm run build

# ---------- Etapa 2: nginx ----------
FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
