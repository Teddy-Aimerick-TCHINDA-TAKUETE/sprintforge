# --- Etape 1 : compilation ---
FROM node:22-alpine AS build
WORKDIR /app

# Copie des manifestes seuls d'abord : couche mise en cache par Docker tant que
# les dependances ne changent pas (meme principe que le Dockerfile backend).
COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npm run build

# --- Etape 2 : service statique ---
# Nginx sert les fichiers statiques compiles ET relaie les appels /api vers le
# backend (voir nginx.conf) : le navigateur ne voit qu'une seule origine,
# aucune configuration CORS n'est necessaire en production.
FROM nginx:1.27-alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
    CMD wget --quiet --tries=1 --spider http://localhost:80/ || exit 1
