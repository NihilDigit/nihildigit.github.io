import { defineConfig } from 'astro/config';

export default defineConfig({
  site: 'https://nihildigit.dev',
  output: 'static',
  trailingSlash: 'ignore',
  build: {
    format: 'directory',
  },
});
