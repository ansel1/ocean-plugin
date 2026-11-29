/**
 * highlight.js language definition for the Ocean programming language (SPEC.md).
 */
export function oceanLanguage(hljs) {
  const NESTED_BLOCK_COMMENT = hljs.COMMENT('/\\*', '\\*/', {
    contains: ['self'],
  });

  const KEYWORDS = {
    keyword: [
      'any',
      'as',
      'asm',
      'break',
      'case',
      'continue',
      'default',
      'defer',
      'else',
      'enum',
      'extern',
      'fallthrough',
      'for',
      'forward',
      'func',
      'goto',
      'if',
      'import',
      'interface',
      'match',
      'mixed',
      'package',
      'panic',
      'range',
      'return',
      'struct',
      'switch',
      'type',
    ],
    type: [
      'int',
      'i8',
      'i16',
      'i32',
      'i64',
      'uint',
      'u8',
      'u16',
      'u32',
      'u64',
      'float',
      'f32',
      'f64',
      'bool',
      'string',
      'void',
      'varint',
      'varuint',
      'any',
      'mixed',
      'array',
      'buffer',
      'map',
      'Result',
      'Optional',
    ],
    literal: ['true', 'false', 'null'],
    built_in: [
      'len',
      'sizeof',
      'zero',
      'make',
      'new',
      'free',
      'delete',
      'recover',
    ],
  };

  const STRING_ESCAPE = {
    className: 'subst',
    variants: [
      { match: /\\(?:[abefnrtv\\'"?]|x[0-9a-fA-F]{2}|u[0-9a-fA-F]{4}|U[0-9a-fA-F]{8}|[0-7]{1,3}|\r?\n)/ },
      { match: /\{\}/ },
    ],
  };

  const INTERPRETED_STRING = {
    className: 'string',
    begin: '"',
    end: '"',
    illegal: /\n/,
    contains: [STRING_ESCAPE],
  };

  const RAW_STRING = {
    className: 'string',
    begin: '`',
    end: '`',
  };

  const CHAR_LITERAL = {
    className: 'string',
    begin: "'",
    end: "'",
    illegal: /\n/,
    contains: [STRING_ESCAPE],
  };

  const NUMBERS = {
    className: 'number',
    variants: [
      { match: /\b0[xX][0-9a-fA-F]+(?:\.[0-9a-fA-F]+)?\b/ },
      { match: /\b0[bB][01]+(?:\.[01]+)?\b/ },
      { match: /\b0[oO][0-7]+(?:\.[0-7]+)?\b/ },
      { match: /\b[0-9]+(?:\.[0-9]+)?(?:[eE][+-]?[0-9]+)?\b/ },
    ],
    relevance: 0,
  };

  const FUNC_DECL = {
    className: 'function',
    beginKeywords: 'func',
    end: /[\{;]|$/,
    excludeEnd: true,
    contains: [
      hljs.TITLE_MODE,
      {
        className: 'params',
        begin: /\(/,
        end: /\)/,
        keywords: KEYWORDS,
        contains: [INTERPRETED_STRING, RAW_STRING, CHAR_LITERAL, NUMBERS, hljs.C_LINE_COMMENT_MODE, NESTED_BLOCK_COMMENT],
      },
    ],
  };

  const TYPE_DECL = {
    className: 'title.class',
    beginKeywords: 'struct enum interface type',
    end: /[\{<;]|$/,
    excludeEnd: true,
    contains: [hljs.TITLE_MODE],
  };

  return {
    name: 'Ocean',
    aliases: ['oc'],
    keywords: KEYWORDS,
    contains: [
      hljs.C_LINE_COMMENT_MODE,
      NESTED_BLOCK_COMMENT,
      INTERPRETED_STRING,
      RAW_STRING,
      CHAR_LITERAL,
      NUMBERS,
      FUNC_DECL,
      TYPE_DECL,
    ],
  };
}

export async function registerOceanHighlight() {
  for (const modName of ['highlight.js', 'highlight.js/lib/core']) {
    try {
      const mod = await import(modName);
      const hljs = mod?.default || mod;
      if (hljs && typeof hljs.registerLanguage === 'function') {
        if (!hljs.getLanguage || !hljs.getLanguage('ocean')) {
          hljs.registerLanguage('ocean', oceanLanguage);
        }
        return true;
      }
    } catch {
      // Optional dependency not present in this runtime.
    }
  }
  return false;
}
