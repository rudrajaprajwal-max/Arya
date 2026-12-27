import { calculateNumerology, reduceNumber } from './numerology-engine.mjs';

const HEBREW_GEMATRIA = Object.freeze({
  'א':1,'ב':2,'ג':3,'ד':4,'ה':5,'ו':6,'ז':7,'ח':8,'ט':9,
  'י':10,'כ':20,'ך':20,'ל':30,'מ':40,'ם':40,'נ':50,'ן':50,
  'ס':60,'ע':70,'פ':80,'ף':80,'צ':90,'ץ':90,'ק':100,'ר':200,'ש':300,'ת':400
});
const LO_SHU = Object.freeze([[4,9,2],[3,5,7],[8,1,6]]);
function validDate(value) {
  if (typeof value !== 'string' || !/^\d{4}-\d{2}-\d{2}$/.test(value)) throw new Error('dateOfBirth must use YYYY-MM-DD.');
  const [y,m,d] = value.split('-').map(Number);
  const dt = new Date(Date.UTC(y,m-1,d));
  if (dt.getUTCFullYear() !== y || dt.getUTCMonth() !== m-1 || dt.getUTCDate() !== d) throw new Error('dateOfBirth is not a valid calendar date.');
  return {y,m,d};
}
function digitSum(value) { return String(value).replace(/\D/g,'').split('').reduce((s,x)=>s+Number(x),0); }

export function calculateIndianAnkJyotish({ name, dateOfBirth, nameMapping = 'chaldean' } = {}) {
  const {d} = validDate(dateOfBirth);
  if (!['chaldean','pythagorean'].includes(nameMapping)) throw new Error('nameMapping must be chaldean or pythagorean.');
  const nameResult = name ? calculateNumerology({name,dateOfBirth,system:nameMapping}) : null;
  return {
    system: 'indian_ank_jyotish',
    profile: 'mulank-bhagyank-namank-v1',
    mulank: reduceNumber(d, false),
    bhagyank: reduceNumber(digitSum(dateOfBirth), false),
    namank: nameResult?.expression ?? null,
    nameMapping: name ? nameMapping : null,
    convention: 'Mulank = birth day; Bhagyank = all DOB digits; Namank = selected explicit Latin-letter mapping.',
    verificationStatus: 'provisional-practitioner-review-required',
    note: 'Ank Jyotish traditions vary. This is one declared contemporary profile, not a claim that this is a single classical or universally Vedic standard.'
  };
}

export function calculateLoShu({ dateOfBirth } = {}) {
  validDate(dateOfBirth);
  const digits = String(dateOfBirth).replace(/\D/g,'').split('').map(Number).filter(n=>n>=1 && n<=9);
  const counts = Object.fromEntries(Array.from({length:9},(_,i)=>[String(i+1),digits.filter(n=>n===i+1).length]));
  const grid = LO_SHU.map(row=>row.map(n=>({number:n,count:counts[String(n)]})));
  return {
    system:'lo_shu', profile:'lo-shu-3x3-date-grid-v1', dateOfBirth, grid, counts,
    missingNumbers:Object.keys(counts).filter(n=>counts[n]===0).map(Number),
    repeatedNumbers:Object.keys(counts).filter(n=>counts[n]>1).map(Number),
    zeroHandling:'zero digits are excluded from the 1-9 grid',
    verificationStatus:'arithmetic-verified-interpretation-school-dependent',
    source:'https://mathworld.wolfram.com/LoShu.html'
  };
}

export function calculateHebrewGematria({ text, method = 'standard' } = {}) {
  if (typeof text !== 'string' || !text.trim()) throw new Error('Hebrew text is required; transliteration is not silently converted.');
  if (method !== 'standard') throw new Error('Only standard gematria is implemented; select a separately verified method when available.');
  // Hebrew niqqud and cantillation are combining marks, not separate gematria letters.
  // Normalize to decomposed Unicode and omit marks while retaining the original input.
  const normalized = text.normalize('NFD');
  const characters = [...normalized].filter(ch => !/\p{M}/u.test(ch));
  const letters = characters.filter(ch=>Object.hasOwn(HEBREW_GEMATRIA,ch));
  const unsupported = characters.filter(ch=>!Object.hasOwn(HEBREW_GEMATRIA,ch) && !/\s|[.,;:!?׳״'"]/u.test(ch));
  if (!letters.length || unsupported.length) throw new Error('Provide Hebrew letters only (spaces and common punctuation are allowed).');
  const breakdown = letters.map(letter=>({letter,value:HEBREW_GEMATRIA[letter]}));
  return {
    system:'kabbalah_gematria', method, originalText:text,
    total:breakdown.reduce((sum,item)=>sum+item.value,0), breakdown,
    verificationStatus:'standard-letter-values-checked; interpretation-requires-traditional-source',
    source:'https://www.chabad.org/library/article_cdo/aid/5541252/jewish/What-Is-Gematria.htm',
    note:'A shared numerical value alone does not establish a meaningful spiritual connection; interpretive claims require an appropriate source.'
  };
}
