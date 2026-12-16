# JobPilot frontend

React 19 + Vite + Tailwind CSS 4. Talks to the Spring Boot API only through `src/services/*` (one Axios instance in `services/api.js` adds the JWT and logs the user out on a 401).

## Scripts
```
npm install
npm run dev      # http://localhost:5173
npm run build
npm run lint
npm test
```
Copy `.env.example` to `.env` and set `VITE_API_URL` (default `http://localhost:8080/api/v1`).

## Structure
`src/` → `components/{ui,common,layout,theme,jobs,resume,applications,dashboard}`, `pages/` (+ `pages/admin`), `layouts/`, `routes/` (route guards), `context/`, `hooks/`, `services/`, `utils/`, `styles/`.

## Branding
`components/common/BrandLogo.jsx` is the only place the compass icon is rendered (Lucide `Compass`, white on `#2563EB`). Swap its body for a custom SVG and the header, sidebar, auth pages, landing page and loading screen all update. `public/favicon.svg` is the favicon.

## Theme
`context/ThemeContext.jsx` stores Light / Dark / System in `localStorage` (`jobpilot-theme`). A small inline script in `index.html` sets the `dark` class before first paint, so there is no flash. Colours are CSS variables in `styles/index.css`; Tailwind's `dark:` variant follows the `dark` class.

## Components
`components/ui/*` follow shadcn/ui's pattern (class-variance-authority + tailwind-merge + Radix where needed) and are owned by this repo, so they can be edited freely.
