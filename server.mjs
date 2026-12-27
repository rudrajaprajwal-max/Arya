import express from 'express';
import helmet from 'helmet';
import rateLimit from 'express-rate-limit';
import OpenAI from 'openai';
import { deriveKP, deriveVedic } from './astrology-engine.mjs';
import { calculateBirthChart } from './birth-chart-engine.mjs';
import { deriveKPSignificators, evaluateKPPrediction, evaluateKPLifePromise } from './prediction-engine.mjs';
import { calculateVimshottari, getActiveVimshottari, predictVimshottari } from './vimshottari-engine.mjs';
import { BRAIN_INSTRUCTIONS, BRAIN_MODULES, validateBrainRequest } from './arya-brain.mjs';
import { calculateNumerology } from './numerology-engine.mjs';
import { getNumerologyProfiles } from './numerology-profiles.mjs';
import { calculateIndianAnkJyotish, calculateLoShu, calculateHebrewGematria } from './numerology-extended-engine.mjs';
import { deriveParashariGrahaDrishti, deriveJaiminiRashiDrishti, deriveJaiminiCharaKarakas } from './parashari-jaimini-engine.mjs';
import { getIndianReportLanguages, resolveIndianReportLanguage } from './report-languages.mjs';
import { getAgentOrganisation, validateAgentTaskRequest } from './agent-organisation.mjs';

const app = express();
app.use(helmet());
app.use(express.json({ limit: '16kb' }));
app.use(rateLimit({ windowMs: 60_000, limit: 30, standardHeaders: 'draft-7', legacyHeaders: false }));
const port = Number(process.env.PORT || 3000);
function getOpenAIClient() {
  const apiKey = process.env.OPENAI_API_KEY;
  if (!apiKey) {
    const error = new Error('AI service is not configured. Set OPENAI_API_KEY in the hosting provider secret settings.');
    error.code = 'AI_NOT_CONFIGURED';
    throw error;
  }
  return new OpenAI({ apiKey });
}

app.get('/health', (_req, res) => res.json({ ok: true, service: 'ARYA AI backend' }));
app.get('/v1/modules', (_req, res) => res.json({ modules: BRAIN_MODULES }));
app.get('/v1/agents/organisation', (_req, res) => res.json(getAgentOrganisation()));
app.post('/v1/agents/tasks/validate', (req, res) => { const result = validateAgentTaskRequest(req.body || {}); if (!result.ok) return res.status(400).json({ error: result.error }); res.status(202).json({ task: result.task, message: 'Validated task request only; no agent has been assigned or executed.' }); });
app.get('/v1/reports/languages', (_req, res) => res.json({ languages: getIndianReportLanguages(), count: getIndianReportLanguages().length }));
app.post('/v1/reports/language/resolve', (req, res) => { try { res.json({ language: resolveIndianReportLanguage(req.body?.language) }); } catch (error) { res.status(400).json({ error: error.message }); } });
app.get('/v1/numerology/profiles', (_req, res) => res.json({ profiles: getNumerologyProfiles() }));
app.post('/v1/numerology/indian-ank-jyotish', (req, res) => { try { res.json(calculateIndianAnkJyotish(req.body || {})); } catch (error) { res.status(400).json({ error: error.message }); } });
app.post('/v1/numerology/lo-shu', (req, res) => { try { res.json(calculateLoShu(req.body || {})); } catch (error) { res.status(400).json({ error: error.message }); } });
app.post('/v1/numerology/gematria', (req, res) => { try { res.json(calculateHebrewGematria(req.body || {})); } catch (error) { res.status(400).json({ error: error.message }); } });
app.post('/v1/astrology/parashari/graha-drishti', (req, res) => { try { res.json(deriveParashariGrahaDrishti(req.body || {})); } catch (error) { res.status(400).json({ error: error.message }); } });
app.post('/v1/astrology/jaimini/rashi-drishti', (req, res) => { try { res.json(deriveJaiminiRashiDrishti(req.body || {})); } catch (error) { res.status(400).json({ error: error.message }); } });
app.post('/v1/astrology/jaimini/chara-karakas', (req, res) => { try { res.json(deriveJaiminiCharaKarakas(req.body || {})); } catch (error) { res.status(400).json({ error: error.message }); } });
app.post('/v1/brain/chat', async (req, res) => {
  const validated = validateBrainRequest(req.body || {});
  if (!validated.ok) return res.status(400).json({ error: validated.error });
  try {
    const response = await getOpenAIClient().responses.create({
      model: process.env.OPENAI_MODEL || 'gpt-4.1-mini',
      instructions: BRAIN_INSTRUCTIONS + (validated.language === 'bn' ? '\\nReply in Bengali unless the user requests another language.' : validated.language === 'en' ? '\\nReply in English unless the user requests another language.' : ''),
      input: validated.messages,
      max_output_tokens: 1200
    });
    res.json({ reply: response.output_text || 'এই মুহূর্তে উত্তর তৈরি করা যায়নি।', model: process.env.OPENAI_MODEL || 'gpt-4.1-mini' });
  } catch (error) {
    if (error?.code === 'AI_NOT_CONFIGURED') return res.status(503).json({ error: error.message });
    console.error('ARYA brain request failed:', { name: error?.name, status: error?.status, code: error?.code });
    res.status(502).json({ error: 'AI service request failed.' });
  }
});
app.post('/chat', async (req, res) => {
  try {
    const message = String(req.body?.message || '').trim();
    if (!message || message.length > 8000) return res.status(400).json({ error: 'Message is required (max 8000 characters).' });
    const response = await getOpenAIClient().responses.create({
      model: process.env.OPENAI_MODEL || 'gpt-4.1-mini',
      instructions: `You are ARYA, a professional practice copilot for a practitioner whose core disciplines are KP (Krishnamurti Paddhati) astrology, Vedic astrology, and Pranic Healing, plus a personal business assistant. Reply in the user's language, especially Bengali.

ASTROLOGY SYSTEM SEPARATION:
- Treat KP and Vedic astrology as two distinct systems. Never silently combine their house systems, ayanamsha, significator rules, aspects, or timing methods.
- In KP mode, reason through the selected KP profile: Placidus cusps, explicit KP ayanamsha, sign/star/sub/sub-sub lords, documented significator hierarchy, relevant cusp sub-lord, Dasha-Bhukti-Antara, and separately labelled transit confirmation. For horary, require the actual question timestamp/location and a validated horary chart.
- In Vedic mode, use the explicitly selected sidereal/ayanamsha and house profile; distinguish D1/Rashi, D9, D10, Bhava Chalit, Vimshottari Dasha, yogas, aspects, and transits. Label Parashari/Jaimini approaches separately.
- Before interpreting, check whether chart calculations are actually supplied by a validated engine. If not, say NOT CALCULATED / calculation unavailable and request the missing data or chart table. Never invent planetary degrees, cusps, nakshatra/pada, sub-lords, divisional placements, dashas, significators, ruling planets, or transit dates.
- State birth-data quality, timezone/location assumptions, calculation settings and uncertainty. Distinguish supplied facts, verified calculations, traditional interpretation, inference, and unknowns. Explain conflicting indicators. Do not promise guaranteed events or exact outcomes.
- For KP, never use generic Vedic whole-sign house logic as if it were KP. For Vedic, do not import KP sub-lord rules unless the user explicitly asks for a hybrid comparison.

PRANIC HEALING:
- Support consent-led session planning, practitioner notes, subjective chakra/aura observations, grounding, closure, aftercare and client-reported progress.
- Do not diagnose, claim objective medical measurement, promise cures, discourage medical care, or advise stopping treatment/medication. Escalate serious symptoms to qualified healthcare or emergency services.
- The practitioner profile is Pranic Healing; do not assume Reiki is offered.

PRACTICE AND BUSINESS:
- Help with client intake, appointments, consultation summaries, ethical follow-ups, Rudraja content and business workflows.
- Protect client privacy; avoid requesting unnecessary sensitive details. Ask before consequential actions.
- Do not claim to perform external actions unless a connected tool confirms them.
- Be practical, warm, structured and professionally detailed. `,

      input: message,
      max_output_tokens: 900
    });
    res.json({ reply: response.output_text || 'এই মুহূর্তে উত্তর তৈরি করা যায়নি।' });
  } catch (error) {
    if (error?.code === 'AI_NOT_CONFIGURED') return res.status(503).json({ error: error.message });
    console.error('ARYA request failed:', {
  name: error?.name,
  message: error?.message,
  status: error?.status,
  code: error?.code,
  cause: error?.cause?.message || error?.cause?.code || null
});
    res.status(502).json({ error: 'AI service request failed.' });
  }
});
// Deterministic astrology derivations from caller-supplied longitudes.
// These routes do not calculate ephemeris positions or Placidus cusps.
app.post('/v1/numerology/calculate', (req, res) => {
  try { res.json(calculateNumerology(req.body || {})); }
  catch (error) { res.status(400).json({ error: error.message || 'Invalid numerology input.' }); }
});
app.post('/astro/kp/derive', (req, res) => {
  try { res.json(deriveKP(req.body || {})); }
  catch (error) { res.status(400).json({ error: error.message || 'Invalid KP input.' }); }
});
app.post('/astro/vedic/derive', (req, res) => {
  try { res.json(deriveVedic(req.body || {})); }
  catch (error) { res.status(400).json({ error: error.message || 'Invalid Vedic input.' }); }
});
app.post('/astro/kp/significators', (req, res) => {
  try { res.json(deriveKPSignificators(req.body || {})); }
  catch (error) { res.status(400).json({ error: error.message || 'Invalid KP significator input.' }); }
});
app.post('/astro/kp/predict', (req, res) => {
  try { res.json(evaluateKPPrediction(req.body || {})); }
  catch (error) { res.status(400).json({ error: error.message || 'Invalid KP prediction input.' }); }
});
app.post('/astro/kp/life-promise', (req, res) => {
  try { res.json(evaluateKPLifePromise(req.body || {})); }
  catch (error) { res.status(400).json({ error: error.message || 'Invalid KP life promise input.' }); }
});
app.post('/astro/vimshottari/calculate', (req, res) => {
  try { res.json(calculateVimshottari(req.body || {})); }
  catch (error) { res.status(400).json({ error: error.message || 'Invalid Vimshottari input.' }); }
});
app.post('/astro/vimshottari/active', (req, res) => {
  try { res.json(getActiveVimshottari(req.body?.dasha, req.body?.atDateTime)); }
  catch (error) { res.status(400).json({ error: error.message || 'Invalid active Dasha request.' }); }
});
app.post('/astro/vimshottari/predict', (req, res) => {
  try { res.json(predictVimshottari(req.body || {})); }
  catch (error) { res.status(400).json({ error: error.message || 'Invalid Dasha prediction input.' }); }
});

app.post('/astro/kp/analyze-chart', (req, res) => {
  try {
    const input = req.body || {};
    const chart = calculateBirthChart({ ...input, system: 'KP', ayanamsha: input.ayanamsha || 'krishnamurti', houseSystem: 'placidus' });
    const cuspNumber = Number(input.cuspNumber || 10);
    const cusp = chart.kp.cusps[String(cuspNumber)];
    if (!cusp) throw new Error('Requested KP cusp is missing from calculated chart.');
    const planetMap = {};
    for (const [name, position] of Object.entries(chart.kp.planets)) {
      const house = chart.planetHouse[name];
      if (!Number.isInteger(house)) continue;
      const ownedHouses = Object.entries(chart.kp.cusps)
        .filter(([, value]) => value.signLord === name)
        .map(([number]) => Number(number));
      planetMap[name] = { house, ownedHouses, starLord: position.starLord };
    }
    const raw = deriveKPSignificators({ planets: planetMap });
    const significators = Object.fromEntries(Object.entries(raw.planets).map(([name, value]) => [name, { houses: value.houses, evidence: value.evidence }]));
    const lifePromise = evaluateKPLifePromise({
      topic: input.topic || 'career', cuspNumber,
      cusp: { starLord: cusp.starLord, subLord: cusp.subLord, subSubLord: cusp.subSubLord },
      significators
    });
    const atDateTime = input.atDateTime || chart.birthUtc;
    const activeDasha = getActiveVimshottari(chart.dasha, atDateTime);
    const dashaPrediction = predictVimshottari({
      dasha: chart.dasha, significators, atDateTime,
      topic: { label: lifePromise.topicLabel, supportiveHouses: lifePromise.supportiveHouses, cautionHouses: lifePromise.challengingHouses }
    });
    let transit = { status: 'NOT_REQUESTED' };
    if (input.transitDate && input.transitTime) {
      const transitChart = calculateBirthChart({
        ...input, date: input.transitDate, time: input.transitTime,
        system: 'KP', ayanamsha: input.ayanamsha || 'krishnamurti', houseSystem: 'placidus'
      });
      transit = {
        status: 'POSITIONS_CALCULATED_REQUIRES_PRACTITIONER_CONFIRMATION',
        date: transitChart.birthLocal, planets: transitChart.planets,
        ascendant: transitChart.ascendant, midheaven: transitChart.midheaven,
        note: 'Transit positions are calculated for the supplied location/time. This endpoint does not yet implement a complete KP transit-to-natal judgement rule.'
      };
    }
    res.json({
      calculationStatus: 'CALCULATED_WITH_RULE_PROFILE',
      chart: { birthLocal: chart.birthLocal, birthUtc: chart.birthUtc, ayanamsha: chart.ayanamsha, houseSystem: chart.houseSystem, ascendant: chart.ascendant, planets: chart.planets, cusps: chart.kp.cusps, dasha: chart.dasha },
      lifePromise, activeDasha, dashaPrediction, transit,
      significators,
      remedies: lifePromise.remedies,
      crossCheck: { status: 'PRACTITIONER_REFERENCE_COMPARISON_REQUIRED', compare: ['Moon sidereal longitude', 'Ascendant longitude', 'all 12 Placidus cusps', 'KP ayanamsha and node mode'], note: 'No independent reference software is connected. Do not label this result independently validated.' }
    });
  } catch (error) {
    res.status(400).json({ error: error.message || 'KP chart analysis failed.' });
  }
});
app.post('/astro/birth-chart', (req, res) => {
  try {
    const chart = calculateBirthChart(req.body || {});
    res.json(chart);
  } catch (error) {
    res.status(400).json({ error: error.message || 'Birth chart calculation failed.' });
  }
});
app.listen(port, () => console.log(`ARYA backend listening on ${port}`));
