import test from 'node:test';
import assert from 'node:assert/strict';
import { getIndianReportLanguages, resolveIndianReportLanguage } from '../report-languages.mjs';

test('report language catalogue contains all 22 Eighth Schedule languages', () => {
  const languages = getIndianReportLanguages();
  assert.equal(languages.length, 22);
  assert.equal(new Set(languages.map(item => item.code)).size, 22);
});

test('report language options expose native labels and font metadata', () => {
  for (const language of getIndianReportLanguages()) {
    assert.ok(language.nativeName);
    assert.ok(language.script);
    assert.ok(language.fontFamily);
    assert.equal(language.pdfStatus, 'font-qa-required');
  }
});

test('language resolver returns a selected Indian language', () => {
  assert.equal(resolveIndianReportLanguage('bn').nativeName, 'বাংলা');
  assert.equal(resolveIndianReportLanguage('ta').name, 'Tamil');
});

test('language resolver rejects unsupported or missing codes', () => {
  assert.throws(() => resolveIndianReportLanguage('xx'), /Unsupported report language/);
  assert.throws(() => resolveIndianReportLanguage(undefined), /Unsupported report language/);
});
