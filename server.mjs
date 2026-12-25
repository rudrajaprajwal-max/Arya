import express from 'express';
import helmet from 'helmet';
import rateLimit from 'express-rate-limit';
import OpenAI from 'openai';
import { deriveKP, deriveVedic } from './astrology-engine.mjs';
import { calculateBirthChart } from './birth-chart-engine.mjs';
import { deriveKPSignificators, evaluateKPPrediction, evaluateKPLifePromise } from './prediction-engine.mjs';
import { calculateVimshottari, getActiveVimshottari, predictVimshottari } from './vimshottari-engine.mjs';

const app = express();
app.use(helmet());
app.use(express.json({ limit: '16kb' }));
app.use(rateLimit({ windowMs: 60_000, limit: 30, standardHeaders: 'draft-7', legacyHeaders: false }));
const port = Number(process.env.PORT || 3000);
const client = new OpenAI({ apiKey: process.env.OPENAI_API_KEY });

app.get('/health', (_req, res) => res.json({ ok: true, service: 'ARYA AI backend' }));
app.post('/chat', async (req, res) => {
  try {
    const message = String(req.body?.message || '').trim();
    if (!message || message.length > 8000) return res.status(400).json({ error: 'Message is required (max 8000 characters).' });
    const response = await client.responses.create({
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
app.post('/astro/birth-chart', (req, res) => {
  try {
    const chart = calculateBirthChart(req.body || {});
    res.json(chart);
  } catch (error) {
    res.status(400).json({ error: error.message || 'Birth chart calculation failed.' });
  }
});
app.listen(port, () => console.log(`ARYA backend listening on ${port}`));
