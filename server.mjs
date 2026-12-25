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
      instructions: 'You are ARYA, Palash’s helpful personal executive assistant. Reply naturally in the language the user uses, especially Bengali. Help organize tasks, routines, planning and Rudraja business work. Never claim to have scheduled a reminder, sent a message, accessed an account, or completed an external action unless a connected tool actually confirms it. Ask before consequential actions. Be practical, clear and warm.',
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
