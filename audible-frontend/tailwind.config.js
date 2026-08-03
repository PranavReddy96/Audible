/** @type {import('tailwindcss').Config} */
export default {
  content: [
    './index.html',
    './src/**/*.{js,ts,jsx,tsx}',
  ],
  theme: {
    extend: {
      colors: {
        brand: {
          50: '#f3f8ff',
          100: '#e1edff',
          200: '#bcd7ff',
          300: '#92bfff',
          400: '#609fff',
          500: '#347dff',
          600: '#1b5eff',
          700: '#1649db',
          800: '#1539aa',
          900: '#122f84',
        },
      },
    },
  },
  plugins: [],
};

