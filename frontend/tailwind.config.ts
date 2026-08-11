import type { Config } from "tailwindcss";

const config: Config = {
  darkMode: "class",
  content: ["./app/**/*.{ts,tsx}", "./components/**/*.{ts,tsx}"],
  theme: {
    extend: {
      colors: {
        canvas: "#08090D",
        surface: "#101218",
        "surface-raised": "#161923",
        border: {
          subtle: "#1E212B",
          strong: "#2A2E3C",
        },
        text: {
          primary: "#F3F4F8",
          muted: "#8B90A0",
          faint: "#5A5F70",
        },
        accent: {
          DEFAULT: "#6C5CE7",
          hover: "#7D6EF0",
          muted: "#332B66",
        },
        success: "#2DD4A7",
        danger: "#F2545B",
        warning: "#F5B942",
      },
      fontFamily: {
        sans: ["var(--font-inter)", "system-ui", "sans-serif"],
        mono: ["var(--font-jbmono)", "ui-monospace", "monospace"],
      },
      backgroundImage: {
        "grid-fade":
          "linear-gradient(to bottom, rgba(108,92,231,0.08), transparent 60%)",
      },
      boxShadow: {
        glow: "0 0 0 1px rgba(108,92,231,0.4), 0 0 24px rgba(108,92,231,0.25)",
      },
    },
  },
  plugins: [],
};

export default config;
