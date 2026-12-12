import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// Dev server: forwards API calls and short-code redirects to Spring Boot on :8081.
const backend = "http://localhost:8081";

export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    proxy: {
      "/api": backend,
      "^/[0-9A-Za-z]{1,10}$": backend,
    },
  },
});
