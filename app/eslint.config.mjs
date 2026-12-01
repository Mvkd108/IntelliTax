import { defineConfig } from 'eslint/config';
import expoConfig from 'eslint-config-expo/flat.js';
import noComments from './eslint-rules/no-comments.mjs';

export default defineConfig([
  expoConfig,
  { ignores: ['dist/*', '.expo/*', 'node_modules/*'] },
  {
    files: ['**/*.{js,mjs,cjs,ts,tsx}'],
    plugins: { local: { rules: { 'no-comments': noComments } } },
    rules: { 'local/no-comments': 'error' },
  },
]);
