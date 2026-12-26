const PYTHAGOREAN = Object.freeze({
  a:1,b:2,c:3,d:4,e:5,f:6,g:7,h:8,i:9,j:1,k:2,l:3,m:4,n:5,o:6,p:7,q:8,r:9,s:1,t:2,u:3,v:4,w:5,x:6,y:7,z:8
});
const CHALDEAN = Object.freeze({
  a:1,i:1,j:1,q:1,y:1,b:2,k:2,r:2,c:3,g:3,l:3,s:3,d:4,m:4,t:4,e:5,h:5,n:5,x:5,u:6,v:6,w:6,o:7,z:7,f:8,p:8
});
export function reduceNumber(value, keepMasterNumbers = true) {
  let n = Math.abs(Math.trunc(Number(value)));
  while (n > 9 && !(keepMasterNumbers && (n === 11 || n === 22 || n === 33))) {
    n = String(n).split('').reduce((sum, digit) => sum + Number(digit), 0);
  }
  return n;
}
function sumDigits(value) {
  return String(value).replace(/\D/g, '').split('').reduce((sum, digit) => sum + Number(digit), 0);
}
export function calculateNumerology({ name, dateOfBirth, system = 'pythagorean' } = {}) {
  const map = system === 'chaldean' ? CHALDEAN : system === 'pythagorean' ? PYTHAGOREAN : null;
  if (!map) throw new Error('system must be pythagorean or chaldean.');
  if (typeof dateOfBirth !== 'string' || !/^\d{4}-\d{2}-\d{2}$/.test(dateOfBirth)) throw new Error('dateOfBirth must use YYYY-MM-DD.');
  const [year, month, day] = dateOfBirth.split('-').map(Number);
  const dt = new Date(Date.UTC(year, month - 1, day));
  if (dt.getUTCFullYear() !== year || dt.getUTCMonth() !== month - 1 || dt.getUTCDate() !== day) throw new Error('dateOfBirth is not a valid calendar date.');
  const lifePath = reduceNumber(sumDigits(dateOfBirth));
  const birthday = reduceNumber(day);
  let nameTotal = null;
  if (name !== undefined && name !== null && String(name).trim()) {
    const normalized = String(name).normalize('NFD').replace(/[\\u0300-\\u036f]/g, '').toLowerCase();
    const letters = [...normalized].filter(char => /\\p{L}/u.test(char));
    if (!letters.length) throw new Error('name must contain at least one supported Latin letter.');
    if (letters.some(char => !Object.hasOwn(map, char))) {
      throw new Error('name contains unsupported letters. Supply a validated Latin transliteration; Bengali and other scripts are not silently converted.');
    }
    nameTotal = letters.reduce((sum, char) => sum + map[char], 0);
      .reduce((sum, char) => sum + (map[char] || 0), 0);
  }
  return {
    system, dateOfBirth, lifePath, birthday,
    expression: nameTotal === null ? null : reduceNumber(nameTotal),
    rawNameTotal: nameTotal,
    method: system === 'pythagorean' ? 'Pythagorean letter mapping A=1..I=9 repeating' : 'Chaldean letter mapping; compound totals retained for transparency',
    note: 'Numerology is a traditional symbolic system, not a scientifically validated predictor. Verify spelling/transliteration and chosen reduction rules before interpretation.'
  };
}
