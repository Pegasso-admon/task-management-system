/** @type {import('tailwindcss').Config} */
export default {
    content: [
        "./index.html",
        "./src/**/*.{js,ts,jsx,tsx}",
    ],
    theme: {
        extend: {
            colors: {
                background: '#00191F', // Deep Navy
                surface: {
                    DEFAULT: '#004A5A',
                    light: '#00657C',
                },
                primary: {
                    DEFAULT: '#00B9E2', // Cyan Bright
                    hover: '#019CC0',
                    dark: '#00819E',
                },
                text: {
                    DEFAULT: '#FFFFFF',
                    muted: '#94A3B8',
                }
            },
            fontFamily: {
                sans: ['Inter', 'sans-serif'],
            }
        },
    },
    plugins: [],
}
