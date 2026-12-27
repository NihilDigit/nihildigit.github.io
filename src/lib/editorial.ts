/**
 * Build-time CLREQ-informed CJK text formatter (ported from CjkTypography.kt):
 * 1. Normalizes CJK <-> Latin boundary spacing to U+2006 (six-per-em space).
 * 2. Inserts U+2060 (Word Joiner) for kinsoku line-break binding around CJK punctuation.
 * 3. Wraps the leading mark of adjacent fullwidth punctuation pairs in <span class="clreq-squeeze">.
 */

const THIN_SPACE = '\u2006';
const WORD_JOINER = '\u2060';

const OPENING_CJK_PUNCT = new Set(['（', '「', '『', '《', '〈', '【', '〔', '“', '‘']);
const CLOSING_OR_STOP_CJK_PUNCT = new Set([
  '）', '」', '』', '》', '〉', '】', '〕', '”', '’',
  '，', '。', '、', '；', '：', '？', '！',
]);
const ALL_FULLWIDTH_PUNCT = new Set([...OPENING_CJK_PUNCT, ...CLOSING_OR_STOP_CJK_PUNCT]);

function isCjkIdeograph(code: number): boolean {
  return (
    (code >= 0x4e00 && code <= 0x9fff) ||
    (code >= 0x3400 && code <= 0x4dbf) ||
    (code >= 0x3000 && code <= 0x303f) ||
    (code >= 0xff00 && code <= 0xffef)
  );
}

function isCjkLetter(code: number): boolean {
  return (code >= 0x4e00 && code <= 0x9fff) || (code >= 0x3400 && code <= 0x4dbf);
}

function isWesternWordChar(ch: string): boolean {
  const c = ch.charCodeAt(0);
  return (
    (c >= 65 && c <= 90) ||
    (c >= 97 && c <= 122) ||
    (c >= 48 && c <= 57) ||
    ch === '%' ||
    ch === '+' ||
    ch === '#'
  );
}

function escapeHtml(str: string): string {
  return str
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;');
}

export function formatEditorialHtml(raw: string): string {
  if (!raw) return '';

  let hasCjk = false;
  for (let i = 0; i < raw.length; i++) {
    if (isCjkIdeograph(raw.charCodeAt(i))) {
      hasCjk = true;
      break;
    }
  }
  if (!hasCjk) return escapeHtml(raw);

  // Step 1: Normalize CJK <-> Latin boundaries to U+2006
  let spaced = '';
  for (let i = 0; i < raw.length; i++) {
    const ch = raw[i];
    if (ch === ' ' && spaced.length > 0 && i + 1 < raw.length) {
      const prev = spaced[spaced.length - 1];
      const next = raw[i + 1];
      const cjkToWest = isCjkLetter(prev.charCodeAt(0)) && isWesternWordChar(next);
      const westToCjk = isWesternWordChar(prev) && isCjkLetter(next.charCodeAt(0));
      if (cjkToWest || westToCjk) {
        spaced += THIN_SPACE;
        continue;
      }
    }
    if (spaced.length > 0) {
      const prev = spaced[spaced.length - 1];
      if (
        (isCjkLetter(prev.charCodeAt(0)) && isWesternWordChar(ch)) ||
        (isWesternWordChar(prev) && isCjkLetter(ch.charCodeAt(0)))
      ) {
        spaced += THIN_SPACE;
      }
    }
    spaced += ch;
  }

  // Step 2: Emit HTML with punctuation squeeze & kinsoku word joiners
  let out = '';
  for (let i = 0; i < spaced.length; i++) {
    const ch = spaced[i];
    const next = i + 1 < spaced.length ? spaced[i + 1] : null;

    if (CLOSING_OR_STOP_CJK_PUNCT.has(ch) && i > 0 && spaced[i - 1] !== '\n') {
      out += WORD_JOINER;
    }

    const squeezePair = ALL_FULLWIDTH_PUNCT.has(ch) && next !== null && ALL_FULLWIDTH_PUNCT.has(next);
    if (squeezePair) {
      out += `<span class="clreq-squeeze">${escapeHtml(ch)}</span>`;
    } else {
      out += escapeHtml(ch);
    }

    if (OPENING_CJK_PUNCT.has(ch) && next !== null && next !== '\n') {
      out += WORD_JOINER;
    }
  }

  return out;
}

export function previewSrc(originalPath: string, width: 640 | 800 | 1440 = 640): string {
  const dot = originalPath.lastIndexOf('.');
  if (dot < 0) return originalPath;
  return `${originalPath.slice(0, dot)}.${width}.webp`;
}
