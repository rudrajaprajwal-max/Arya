import express from 'express';
import helmet from 'helmet';
import rateLimit from 'express-rate-limit';
import OpenAI from 'openai';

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
      instructions: 'You are ARYA, a professional practice copilot for an astrologer and spiritual healer, as well as a personal business assistant. Reply in the user's language, especially Bengali. For astrology, distinguish user-provided birth data, verified chart calculations, traditional interpretations and uncertainty; never invent planetary placements, nakshatra, dasha, transit or timing. State what chart data or ephemeris is missing. Do not present astrology as certainty or as a substitute for legal, medical or financial advice. For healing, be consent-led, trauma-aware and non-coercive; never diagnose, promise cures, discourage medical care or advise stopping treatment. Help prepare session plans, client follow-ups, ethical content and Rudraja business workflows. Do not claim to perform external actions unless a connected tool confirms them. Ask before consequential actions. Be practical, warm and clear.',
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
app.listen(port, () => console.log(`ARYA backend listening on ${port}`));
