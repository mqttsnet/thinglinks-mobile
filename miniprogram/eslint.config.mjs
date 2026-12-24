import stylistic from '@stylistic/eslint-plugin'
import perfectionist from 'eslint-plugin-perfectionist'
import vue from 'eslint-plugin-vue'
import tseslint from 'typescript-eslint'

export default tseslint.config(
  { ignores: ['dist', '**/generated', 'src/locales', 'src/uni-pages.d.ts'] },
  tseslint.configs.recommended,
  vue.configs['flat/recommended'],
  stylistic.configs.customize({ braceStyle: 'stroustrup', quoteProps: 'consistent-as-needed' }),
  { files: ['**/*.vue'], languageOptions: { parserOptions: { parser: tseslint.parser } } },
  {
    plugins: { perfectionist },
    rules: {
      'perfectionist/sort-imports': ['error', {
        groups: ['type', ['builtin', 'external'], 'internal', ['parent', 'sibling', 'index'], 'side-effect-style', 'side-effect', 'unknown'],
        internalPattern: ['^@/'],
        newlinesBetween: 'ignore',
      }],
      'perfectionist/sort-named-imports': 'error',

      '@stylistic/arrow-parens': ['error', 'as-needed', { requireForBlockBody: true }],
      // 简单的判断和回调写在一行，读起来更紧凑
      '@stylistic/max-statements-per-line': 'off',
      '@stylistic/member-delimiter-style': ['error', { multiline: { delimiter: 'none' }, singleline: { delimiter: 'comma' } }],
      '@stylistic/operator-linebreak': ['error', 'before'],

      'prefer-const': ['error', { destructuring: 'all', ignoreReadBeforeAssign: true }],
      '@typescript-eslint/no-unused-vars': ['error', { argsIgnorePattern: '^_', varsIgnorePattern: '^_', destructuredArrayIgnorePattern: '^_', ignoreRestSiblings: true }],
      '@typescript-eslint/consistent-type-imports': ['error', { disallowTypeAnnotations: false }],
      '@typescript-eslint/no-unused-expressions': ['error', { allowShortCircuit: true, allowTernary: true }],

      'vue/block-order': ['error', { order: ['script', 'template', 'style'] }],
      'vue/multi-word-component-names': 'off',
      'vue/max-attributes-per-line': 'off',
      'vue/singleline-html-element-content-newline': 'off',
      'vue/require-default-prop': 'off',
      'vue/attributes-order': 'off',
      // 小程序的原生组件，例如 <input>，和官方文档的写法一致
      'vue/html-self-closing': ['error', { html: { void: 'never', normal: 'always', component: 'always' } }],
    },
  },
)
