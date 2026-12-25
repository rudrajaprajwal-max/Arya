/**
 * ARYA report-language catalogue.
 * The 22 languages listed here are the Eighth Schedule languages of India.
 * Availability in the selector does not imply that PDF font/layout QA is complete.
 */
export const INDIAN_REPORT_LANGUAGES = Object.freeze([
  { code: 'as', name: 'Assamese', nativeName: 'অসমীয়া', script: 'Bengali-Assamese', fontFamily: 'Noto Sans Assamese', pdfStatus: 'font-qa-required' },
  { code: 'bn', name: 'Bengali', nativeName: 'বাংলা', script: 'Bengali', fontFamily: 'Noto Sans Bengali', pdfStatus: 'font-qa-required' },
  { code: 'brx', name: 'Bodo', nativeName: 'बड़ो', script: 'Devanagari', fontFamily: 'Noto Sans Devanagari', pdfStatus: 'font-qa-required' },
  { code: 'doi', name: 'Dogri', nativeName: 'डोगरी', script: 'Devanagari', fontFamily: 'Noto Sans Devanagari', pdfStatus: 'font-qa-required' },
  { code: 'gu', name: 'Gujarati', nativeName: 'ગુજરાતી', script: 'Gujarati', fontFamily: 'Noto Sans Gujarati', pdfStatus: 'font-qa-required' },
  { code: 'hi', name: 'Hindi', nativeName: 'हिन्दी', script: 'Devanagari', fontFamily: 'Noto Sans Devanagari', pdfStatus: 'font-qa-required' },
  { code: 'kn', name: 'Kannada', nativeName: 'ಕನ್ನಡ', script: 'Kannada', fontFamily: 'Noto Sans Kannada', pdfStatus: 'font-qa-required' },
  { code: 'ks', name: 'Kashmiri', nativeName: 'कॉशुर / کٲشُر', script: 'Devanagari or Perso-Arabic (user-selected)', fontFamily: 'Noto Sans Devanagari / Noto Nastaliq Urdu', pdfStatus: 'font-qa-required' },
  { code: 'kok', name: 'Konkani', nativeName: 'कोंकणी', script: 'Devanagari (default; script variants need explicit selection)', fontFamily: 'Noto Sans Devanagari', pdfStatus: 'font-qa-required' },
  { code: 'mai', name: 'Maithili', nativeName: 'मैथिली', script: 'Devanagari', fontFamily: 'Noto Sans Devanagari', pdfStatus: 'font-qa-required' },
  { code: 'ml', name: 'Malayalam', nativeName: 'മലയാളം', script: 'Malayalam', fontFamily: 'Noto Sans Malayalam', pdfStatus: 'font-qa-required' },
  { code: 'mni', name: 'Manipuri (Meitei)', nativeName: 'মেইতেই / মণিপুরী', script: 'Meitei Mayek (Bengali script legacy option)', fontFamily: 'Noto Sans Meetei Mayek / Noto Sans Bengali', pdfStatus: 'font-qa-required' },
  { code: 'mr', name: 'Marathi', nativeName: 'मराठी', script: 'Devanagari', fontFamily: 'Noto Sans Devanagari', pdfStatus: 'font-qa-required' },
  { code: 'ne', name: 'Nepali', nativeName: 'नेपाली', script: 'Devanagari', fontFamily: 'Noto Sans Devanagari', pdfStatus: 'font-qa-required' },
  { code: 'or', name: 'Odia', nativeName: 'ଓଡ଼ିଆ', script: 'Odia', fontFamily: 'Noto Sans Oriya', pdfStatus: 'font-qa-required' },
  { code: 'pa', name: 'Punjabi', nativeName: 'ਪੰਜਾਬੀ', script: 'Gurmukhi', fontFamily: 'Noto Sans Gurmukhi', pdfStatus: 'font-qa-required' },
  { code: 'sa', name: 'Sanskrit', nativeName: 'संस्कृतम्', script: 'Devanagari (other scripts may be selected later)', fontFamily: 'Noto Sans Devanagari', pdfStatus: 'font-qa-required' },
  { code: 'sat', name: 'Santali', nativeName: 'ᱥᱟᱱᱛᱟᱲᱤ', script: 'Ol Chiki', fontFamily: 'Noto Sans Ol Chiki', pdfStatus: 'font-qa-required' },
  { code: 'sd', name: 'Sindhi', nativeName: 'सिन्धी / سنڌي', script: 'Devanagari or Perso-Arabic (user-selected)', fontFamily: 'Noto Sans Devanagari / Noto Nastaliq Urdu', pdfStatus: 'font-qa-required' },
  { code: 'ta', name: 'Tamil', nativeName: 'தமிழ்', script: 'Tamil', fontFamily: 'Noto Sans Tamil', pdfStatus: 'font-qa-required' },
  { code: 'te', name: 'Telugu', nativeName: 'తెలుగు', script: 'Telugu', fontFamily: 'Noto Sans Telugu', pdfStatus: 'font-qa-required' },
  { code: 'ur', name: 'Urdu', nativeName: 'اُردُو', script: 'Perso-Arabic', fontFamily: 'Noto Nastaliq Urdu', pdfStatus: 'font-qa-required' }
]);

export function getIndianReportLanguages() {
  return INDIAN_REPORT_LANGUAGES.map(language => ({ ...language }));
}

export function resolveIndianReportLanguage(code) {
  const language = INDIAN_REPORT_LANGUAGES.find(item => item.code === code);
  if (!language) throw new Error('Unsupported report language. Select one of the listed Indian languages.');
  return { ...language };
}
