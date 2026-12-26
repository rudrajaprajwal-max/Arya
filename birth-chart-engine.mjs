import {
  julianDay, calculatePosition, calculateHouses, getAyanamsaExUt,
  setSiderealMode, Planet, LunarPoint, HouseSystem, SiderealMode,
  CalculationFlag
} from '@swisseph/node';
import { deriveKP, deriveKPSignificators, deriveKPFourStepTheory, deriveVedic } from './astrology-engine.mjs';
import { calculateVimshottari } from './vimshottari-engine.mjs';

const PLANETS = [
  ['Sun', Planet.Sun], ['Moon', Planet.Moon], ['Mercury', Planet.Mercury],
  ['Venus', Planet.Venus], ['Mars', Planet.Mars], ['Jupiter', Planet.Jupiter],
  ['Saturn', Planet.Saturn], ['Uranus', Planet.Uranus], ['Neptune', Planet.Neptune],
  ['Pluto', Planet.Pluto]
];
const NODE_MODES = { mean: LunarPoint.MeanNode, true: LunarPoint.TrueNode };
const AYANAMSHAS = {
  lahiri: SiderealMode.Lahiri,
  krishnamurti: SiderealMode.Krishnamurti,
  raman: SiderealMode.Raman
};
const HOUSE_SYSTEMS = {
  placidus: HouseSystem.Placidus,
  whole_sign: HouseSystem.WholeSign,
  sripati: HouseSystem.Sripati,
  equal: HouseSystem.Equal
};
const norm = x => ((x % 360) + 360) % 360;
const round = x => Math.round(x * 1e7) / 1e7;

function validateBirthInput(input) {
  const { date, time, timezoneOffsetMinutes, latitude, longitude } = input || {};
  if (!/^\d{4}-\d{2}-\d{2}$/.test(String(date || ''))) throw new Error('date must be YYYY-MM-DD');
  if (!/^\d{2}:\d{2}(?::\d{2})?$/.test(String(time || ''))) throw new Error('time must be HH:mm or HH:mm:ss');
  const [y, mo, d] = date.split('-').map(Number);
  const [hh, mm, ss = 0] = time.split(':').map(Number);
  const check = new Date(Date.UTC(y, mo - 1, d));
  if (check.getUTCFullYear() !== y || check.getUTCMonth() !== mo - 1 || check.getUTCDate() !== d || hh > 23 || mm > 59 || ss > 59) throw new Error('Invalid calendar date or local time');
  if (!Number.isInteger(timezoneOffsetMinutes) || Math.abs(timezoneOffsetMinutes) > 14 * 60) throw new Error('timezoneOffsetMinutes is required as minutes east of UTC (India = 330)');
  if (!Number.isFinite(latitude) || latitude < -90 || latitude > 90) throw new Error('latitude must be between -90 and 90');
  if (!Number.isFinite(longitude) || longitude < -180 || longitude > 180) throw new Error('longitude must be between -180 and 180');
  const utc = new Date(Date.UTC(y, mo - 1, d, hh, mm, ss) - timezoneOffsetMinutes * 60000);
  return { utc, local: date + 'T' + time, jd: julianDay(utc.getUTCFullYear(), utc.getUTCMonth() + 1, utc.getUTCDate(), utc.getUTCHours() + utc.getUTCMinutes()/60 + utc.getUTCSeconds()/3600) };
}
function zodiac(longitude) {
  const signs = ['Aries','Taurus','Gemini','Cancer','Leo','Virgo','Libra','Scorpio','Sagittarius','Capricorn','Aquarius','Pisces'];
  const lords = ['Mars','Venus','Mercury','Moon','Sun','Mercury','Venus','Mars','Jupiter','Saturn','Saturn','Jupiter'];
  const index = Math.floor(norm(longitude) / 30);
  const deg = norm(longitude) % 30;
  return { sign: signs[index], signLord: lords[index], degree: Math.floor(deg), minute: Math.floor((deg % 1)*60), second: Math.round((((deg % 1)*60)%1)*60) };
}
function vimshottariBirthBalance(moonLongitude, utcDate) {
  const names = ['Ketu','Venus','Sun','Moon','Mars','Rahu','Jupiter','Saturn','Mercury'];
  const years = [7,20,6,10,7,18,16,19,17];
  const nakLength = 360/27, index = Math.floor(norm(moonLongitude)/nakLength);
  const first = index % 9, travelled = (norm(moonLongitude) % nakLength) / nakLength;
  const lord = names[first], totalYears = years[first], balanceYears = totalYears * (1-travelled);
  const start = new Date(utcDate);
  const balanceDays = balanceYears * 365.2425;
  const end = new Date(start.getTime() + balanceDays * 86400000);
  return { birthMahadasha: lord, totalMahadashaYears: totalYears, elapsedFraction: round(travelled), balanceYears: round(balanceYears), balanceEndsUtc: end.toISOString(), convention: '365.2425-day year; balance is approximate and should be cross-checked against practitioner convention' };
}
export function wholeSignHouseNumber(planetLongitude, ascendantLongitude) {
  if (!Number.isFinite(planetLongitude) || !Number.isFinite(ascendantLongitude)) {
    throw new Error('Planet and Ascendant longitudes must be finite numbers.');
  }
  const planetSign = Math.floor(norm(planetLongitude) / 30);
  const ascendantSign = Math.floor(norm(ascendantLongitude) / 30);
  return ((planetSign - ascendantSign + 12) % 12) + 1;
}
function housePositions(longitude, ascendant) {
  return wholeSignHouseNumber(longitude, ascendant);
}
export function placidusHouseNumber(longitude, cusps) {
  if (!Number.isFinite(longitude)) throw new Error('Planet longitude must be finite.');
  if (!cusps || typeof cusps !== 'object') throw new Error('12 Placidus cusps are required.');
  const values = [];
  for (let i = 1; i <= 12; i++) {
    const value = Number(cusps[i]);
    if (!Number.isFinite(value)) throw new Error('Placidus cusp ' + i + ' must be finite.');
    values.push(norm(value));
  }
  const spans = values.map((start, index) => norm(values[(index + 1) % 12] - start));
  if (spans.some(span => span <= 1e-10)) throw new Error('Placidus cusps must define 12 positive intervals.');
  for (let i = 0; i < 12; i++) {
    const offset = norm(norm(longitude) - values[i]);
    if (offset < spans[i]) return i + 1;
  }
  throw new Error('Planet longitude did not resolve to a Placidus cusp interval.');
}

export function calculateBirthChart(input) {
  const { utc, local, jd } = validateBirthInput(input);
  const system = String(input.system ?? 'VEDIC').toUpperCase();
  if (!['KP', 'VEDIC'].includes(system)) throw new Error('system must be KP or VEDIC.');
  const ayanamshaKey = input.ayanamsha || (system === 'KP' ? 'krishnamurti' : 'lahiri');
  if (!AYANAMSHAS[ayanamshaKey]) throw new Error('Unsupported ayanamsha. Choose lahiri, krishnamurti or raman.');
  // TARA's published KP chart profile uses the true node. Keep Vedic default mean-node,
  // while allowing an explicit nodeMode override for reproducible cross-source comparisons.
  const nodeMode = input.nodeMode || (system === 'KP' ? 'true' : 'mean');
  if (!NODE_MODES[nodeMode]) throw new Error('nodeMode must be mean or true');
  const houseKey = system === 'KP' ? (input.houseSystem || 'placidus') : (input.houseSystem || 'whole_sign');
  if (!HOUSE_SYSTEMS[houseKey]) throw new Error('Unsupported houseSystem.');
  if (system === 'KP' && houseKey !== 'placidus') throw new Error('KP chart profile requires Placidus cusps.');
  if (system === 'VEDIC' && houseKey !== 'whole_sign') throw new Error('Vedic chart profile currently supports whole_sign houses only.');
  
  // Swiss Ephemeris sidereal mode is process-global. The calculation block is synchronous.
  setSiderealMode(AYANAMSHAS[ayanamshaKey]);
  const flags = CalculationFlag.SwissEphemeris | CalculationFlag.Speed;
  const ayanamsha = getAyanamsaExUt(jd, CalculationFlag.SwissEphemeris);
  const tropicalHouses = calculateHouses(jd, input.latitude, input.longitude, HOUSE_SYSTEMS[houseKey]);
  const sidereal = value => norm(value - ayanamsha);
  const planets = {};
  for (const [name, body] of PLANETS) {
    const p = calculatePosition(jd, body, flags);
    const lon = sidereal(p.longitude);
    planets[name] = {
      longitude: round(lon), tropicalLongitude: round(p.longitude),
      latitude: round(p.latitude), speed: round(p.longitudeSpeed),
      retrograde: p.longitudeSpeed < 0, ...zodiac(lon)
    };
  }
  const node = calculatePosition(jd, NODE_MODES[nodeMode], flags);
  const rahuLon = sidereal(node.longitude);
  planets.Rahu = { longitude: round(rahuLon), tropicalLongitude: round(node.longitude), speed: round(node.longitudeSpeed), retrograde: node.longitudeSpeed < 0, ...zodiac(rahuLon) };
  const ketuLon = norm(rahuLon + 180);
  planets.Ketu = { longitude: round(ketuLon), ...zodiac(ketuLon), derivedOppositeOf: 'Rahu' };

  const asc = sidereal(tropicalHouses.ascendant);
  const mc = sidereal(tropicalHouses.mc);
  const cusps = {};
  for (let i=1;i<=12;i++) cusps[i] = round(sidereal(tropicalHouses.cusps[i]));
  const ascData = { longitude: round(asc), ...zodiac(asc) };
  const mcData = { longitude: round(mc), ...zodiac(mc) };
  const base = {
    engine: 'Swiss Ephemeris via @swisseph/node',
    engineVersion: '1.6.0',
    calculationStatus: 'CALCULATED',
    system, birthLocal: local, birthUtc: utc.toISOString(), timezoneOffsetMinutes: input.timezoneOffsetMinutes,
    latitude: input.latitude, longitude: input.longitude, placeLabel: input.placeLabel || null,
    julianDayUT: round(jd), ayanamsha: ayanamshaKey, ayanamshaDegrees: round(ayanamsha),
    nodeMode, houseSystem: houseKey, ascendant: ascData, midheaven: mcData,
    planets, houseCusps: cusps,
    planetHouse: Object.fromEntries(Object.entries(planets).map(([name,p])=>[name, system === 'KP' ? placidusHouseNumber(p.longitude, cusps) : housePositions(p.longitude,asc)])),
    notes: ['Longitude positions are geocentric apparent ecliptic positions from Swiss Ephemeris.', 'House cusps are calculated in the selected house system and shifted by the selected sidereal ayanamsha.', system === 'KP' ? 'KP planet house occupation uses Placidus cusp-to-cusp intervals; Vedic planet houses use whole-sign counting from the sidereal Ascendant.' : 'Vedic planet houses use whole-sign counting from the sidereal Ascendant.']
  };
  if (system === 'KP') {
    const kp = deriveKP({ planets: Object.fromEntries(Object.entries(planets).map(([k,v])=>[k,v.longitude])), cusps });
    const signLordByIndex = ['Mars','Venus','Mercury','Moon','Sun','Mercury','Venus','Mars','Jupiter','Saturn','Saturn','Jupiter'];
    const cuspOwnership = Object.fromEntries(Object.entries(cusps).map(([house,longitude]) => [house, signLordByIndex[Math.floor(norm(longitude)/30)]]));
    const ownedHouses = Object.fromEntries(Object.keys(planets).map(name => [name, Object.entries(cuspOwnership).filter(([,lord]) => lord === planets[name].signLord).map(([house]) => Number(house))]));
    const kpSignificators = Object.fromEntries(Object.entries(kp.planets).map(([name,data]) => {
      const star = data.starLord;
      return [name, {
        occupies: [base.planetHouse[name]],
        owns: ownedHouses[name],
        starLord: star,
        starLordOccupies: base.planetHouse[star] ? [base.planetHouse[star]] : [],
        starLordOwns: ownedHouses[star] || [],
        subLord: data.subLord,
        method: 'Basic occupancy/ownership and star-lord linkage only; not the complete four-step KP significator algorithm.'
      }];
    }));
    const kpPlanetLongitudes = Object.fromEntries(Object.entries(planets).map(([k,v])=>[k,v.longitude]));
    const fourStepSignificators = deriveKPSignificators({ planets: kpPlanetLongitudes, planetHouse: base.planetHouse, cuspOwnership });
    const publishedFourStepTheory = deriveKPFourStepTheory({ planets: kpPlanetLongitudes, planetHouse: base.planetHouse, cuspOwnership, nodePolicy: input.kpNodePolicy || 'none', conjunctionPolicy: input.kpConjunctionPolicy || 'none' });
    return { ...base, kp: { ...kp, cuspLordTable: kp.cusps, cuspOwnership, ownedHouses, significators: kpSignificators, fourStepSignificators, publishedFourStepTheory }, dasha: calculateVimshottari({ moonLongitude: planets.Moon.longitude, birthDateTime: utc, levels: 5, untilYears: 120 }) };
  }
  const vedic = deriveVedic({ planets: Object.fromEntries(Object.entries(planets).map(([k,v])=>[k,v.longitude])) });
  return { ...base, vedic: { ...vedic, ascendantVarga: deriveVedic({ planets: { Ascendant: asc } }).planets.Ascendant }, dasha: calculateVimshottari({ moonLongitude: planets.Moon.longitude, birthDateTime: utc, levels: 5, untilYears: 120 }), dashaAtBirth: vimshottariBirthBalance(planets.Moon.longitude, utc) };
}
