/**
 * ARYA Numerology profile registry.
 *
 * Profiles are intentionally independent. A profile is not marked verified merely
 * because a source exists: verificationStatus describes the implementation/source
 * review state. Unimplemented traditions remain catalogue-only.
 */
export const NUMEROLOGY_PROFILES = Object.freeze({
  pythagorean: {
    id: 'pythagorean', label: 'Pythagorean', status: 'implemented',
    calculation: ['letter mapping', 'life path', 'birthday', 'expression'],
    conventions: ['Latin alphabet A=1..I=9 repeating', 'master numbers 11/22/33 retained'],
    verificationStatus: 'needs-independent-practitioner-review',
    sources: [
      { title: 'Numerology (overview)', url: 'https://www.britannica.com/topic/numerology', role: 'historical/contextual; not a calculation specification' }
    ]
  },
  chaldean: {
    id: 'chaldean', label: 'Chaldean', status: 'implemented',
    calculation: ['letter mapping', 'life path', 'birthday', 'expression', 'compound name total'],
    conventions: ['Chaldean letter mapping', 'compound name total retained for transparency'],
    verificationStatus: 'needs-independent-practitioner-review',
    sources: [
      { title: 'Numerology (overview)', url: 'https://www.britannica.com/topic/numerology', role: 'historical/contextual; not a calculation specification' }
    ]
  },
  indian_vedic: {
    id: 'indian_vedic', label: 'Indian / Vedic numerology', status: 'partially-implemented',
    calculation: ['Mulank from birth day', 'Bhagyank from all DOB digits', 'optional Namank using explicitly selected Chaldean or Pythagorean Latin mapping'],
    pending: ['lineage-specific planetary associations', 'non-Latin name transliteration', 'independent practitioner validation'],
    conventions: ['this is a declared contemporary Ank Jyotish profile, not a universal Vedic standard', 'name mapping must be selected explicitly'],
    verificationStatus: 'provisional-practitioner-review-required',
    sources: [],
    warning: 'Arithmetic functions are implemented for the declared Mulank/Bhagyank/Namank convention; interpretation and planetary associations remain pending.'
  },
  lo_shu: {
    id: 'lo_shu', label: 'Lo Shu', status: 'partially-implemented',
    calculation: ['3x3 date digit grid', 'digit counts', 'missing and repeated digits'],
    pending: ['lineage-specific pattern interpretation', 'independent practitioner validation'],
    conventions: ['3x3 Lo Shu arrangement: 4-9-2 / 3-5-7 / 8-1-6', 'zero digits are excluded from the 1-9 grid'],
    verificationStatus: 'arithmetic-verified-interpretation-school-dependent',
    sources: [
      { title: 'Luo Shu: Ancient Chinese Magic Square on Linear Algebra', url: 'https://journals.sagepub.com/doi/full/10.1177/2158244015585828', role: 'academic context for Luo Shu and the 3x3 magic square' }
    ]
  },
  kabbalah: {
    id: 'kabbalah', label: 'Kabbalah / Hebrew Gematria', status: 'partially-implemented',
    calculation: ['standard Hebrew letter-value sum', 'final-letter forms use standard values'],
    pending: ['milui', 'mispar katan', 'atbash', 'independent traditional/practitioner review'],
    conventions: ['Hebrew source spelling required by default', 'English transliteration must never be silently converted', 'each gematria method is a separate selectable method'],
    verificationStatus: 'standard-letter-values-checked-interpretation-pending',
    sources: [
      { title: 'Gematria FAQ', url: 'https://www.chabad.org/library/article_cdo/aid/6664656/jewish/Gematria-FAQ.htm', role: 'letter values and named calculation methods' },
      { title: 'What Is Gematria?', url: 'https://www.chabad.org/library/article_cdo/aid/5541252/jewish/What-Is-Gematria.htm', role: 'Hebrew letter values and method distinctions' }
    ]
  },
  other_traditional: {
    id: 'other_traditional', label: 'Other traditional systems', status: 'extensible-catalogue-only',
    calculation: [],
    conventions: ['each tradition requires its own named profile, source record, locale/script rules, and review', 'no generic fallback calculator'],
    verificationStatus: 'not-yet-specified',
    sources: [],
    warning: 'A tradition must be named and its rules documented before ARYA can calculate or interpret it.'
  }
});

export function getNumerologyProfiles() {
  return Object.values(NUMEROLOGY_PROFILES);
}
