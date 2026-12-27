// Deterministic derivation from supplied ecliptic longitudes.
// This module does NOT calculate planetary positions or Placidus cusps.
// All input longitudes must be geocentric ecliptic degrees in the same zodiac/profile.
const VIMSHOTTARI = [
  ["Ketu", 7], ["Venus", 20], ["Sun", 6], ["Moon", 10], ["Mars", 7],
  ["Rahu", 18], ["Jupiter", 16], ["Saturn", 19], ["Mercury", 17]
];
const TOTAL = 120;
const NAK_LEN = 360 / 27;
const SIGNS = ["Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces"];
const SIGN_LORDS = ["Mars","Venus","Mercury","Moon","Sun","Mercury","Venus","Mars","Jupiter","Saturn","Saturn","Jupiter"];
const NAK_NAMES = ["Ashwini","Bharani","Krittika","Rohini","Mrigashira","Ardra","Punarvasu","Pushya","Ashlesha","Magha","Purva Phalguni","Uttara Phalguni","Hasta","Chitra","Swati","Vishakha","Anuradha","Jyeshtha","Mula","Purva Ashadha","Uttara Ashadha","Shravana","Dhanishtha","Shatabhisha","Purva Bhadrapada","Uttara Bhadrapada","Revati"];
const norm = x => ((Number(x) % 360) + 360) % 360;
const round = x => Math.round(x * 1e6) / 1e6;
function nakshatraAt(longitude) {
  const lon = norm(longitude);
  const index = Math.min(26, Math.floor(lon / NAK_LEN));
  const within = lon - index * NAK_LEN;
  const pada = Math.min(4, Math.floor(within / (NAK_LEN / 4)) + 1);
  return { index: index + 1, name: NAK_NAMES[index], lord: VIMSHOTTARI[index % 9][0], pada, withinDegrees: round(within) };
}
function subAt(longitude) {
  const lon = norm(longitude);
  const n = Math.min(26, Math.floor(lon / NAK_LEN));
  const within = lon - n * NAK_LEN;
  const first = n % 9;
  let cursor = 0;
  for (let i = 0; i < 9; i++) {
    const entry = VIMSHOTTARI[(first + i) % 9];
    const span = NAK_LEN * entry[1] / TOTAL;
    if (within < cursor + span - 1e-10 || i === 8) {
      const insideSub = within - cursor;
      let subSubCursor = 0, subSub = null;
      for (let j = 0; j < 9; j++) {
        const child = VIMSHOTTARI[(first + i + j) % 9];
        const childSpan = span * child[1] / TOTAL;
        if (insideSub < subSubCursor + childSpan - 1e-10 || j === 8) {
          subSub = { lord: child[0], startWithinSub: round(subSubCursor), endWithinSub: round(subSubCursor + childSpan) };
          break;
        }
        subSubCursor += childSpan;
      }
      return { starLord: VIMSHOTTARI[first][0], subLord: entry[0], subSubLord: subSub.lord, nakshatra: NAK_NAMES[n], nakshatraNumber: n + 1, pada: nakshatraAt(lon).pada, degreesIntoNakshatra: round(within), degreesIntoSub: round(insideSub), subStart: round(cursor), subEnd: round(cursor + span) };
    }
    cursor += span;
  }
}
function vedicVargas(longitude) {
  const lon = norm(longitude), signIndex = Math.floor(lon / 30), within = lon % 30;
  const navPart = Math.min(8, Math.floor((within + 1e-10) / (30 / 9)));
  // Navamsha sequence starts from movable sign itself, fixed sign 9th from it, dual sign 5th from it.
  const modalityStart = signIndex % 3 === 0 ? signIndex : signIndex % 3 === 1 ? (signIndex + 8) % 12 : (signIndex + 4) % 12;
  const d9Index = (modalityStart + navPart) % 12;
  // Dashamsha: odd signs start from same sign; even signs from ninth sign.
  const decan = Math.min(9, Math.floor((within + 1e-10) / 3));
  const d10Start = signIndex % 2 === 0 ? signIndex : (signIndex + 8) % 12;
  const d10Index = (d10Start + decan) % 12;
  return {
    rashi: SIGNS[signIndex], rashiLord: SIGN_LORDS[signIndex], degreesInSign: round(within),
    nakshatra: nakshatraAt(lon),
    d9: { sign: SIGNS[d9Index], lord: SIGN_LORDS[d9Index], part: navPart + 1 },
    d10: { sign: SIGNS[d10Index], lord: SIGN_LORDS[d10Index], part: decan + 1 }
  };
}
function validateLongitudeMap(input, field) {
  if (!input || typeof input !== "object" || Array.isArray(input)) throw new Error(field + " must be an object of named longitudes");
  for (const [name, value] of Object.entries(input)) {
    const numeric = typeof value === "number"
      ? value
      : typeof value === "string" && value.trim() !== ""
        ? Number(value)
        : Number.NaN;
    if (!name.trim() || !Number.isFinite(numeric)) throw new Error(field + " contains invalid longitude for " + name);
  }
}
export function deriveKP({ planets, cusps }) {
  validateLongitudeMap(planets, "planets"); validateLongitudeMap(cusps, "cusps");
  const map = obj => Object.fromEntries(Object.entries(obj).map(([name, longitude]) => {
    const d = subAt(longitude), sign = Math.floor(norm(longitude) / 30);
    return [name, { longitude: round(norm(longitude)), sign: SIGNS[sign], signLord: SIGN_LORDS[sign], ...d }];
  }));
  return { system: "KP", calculationStatus: "DERIVED_FROM_SUPPLIED_LONGITUDES", note: "Planetary positions and Placidus cusps were supplied by the caller; this endpoint does not calculate ephemeris positions or house cusps.", planets: map(planets), cusps: map(cusps) };
}
export function deriveVedic({ planets }) {
  validateLongitudeMap(planets, "planets");
  return { system: "VEDIC", calculationStatus: "DERIVED_FROM_SUPPLIED_LONGITUDES", note: "Planetary positions were supplied by the caller; this endpoint does not calculate an ephemeris chart. Ayanamsha and zodiac profile must be applied before submission.", planets: Object.fromEntries(Object.entries(planets).map(([name, longitude]) => [name, { longitude: round(norm(longitude)), ...vedicVargas(longitude) }])) };
}
export const astrologyConstants = { vimshottari: VIMSHOTTARI, nakshatraLength: NAK_LEN, signs: SIGNS };


/**
 * Four-step KP house significator derivation from an already calculated chart.
 * Step order per selected profile:
 * 1) planets in the star of a house occupant;
 * 2) planets occupying the house;
 * 3) planets in the star of the house owner;
 * 4) the house owner.
 *
 * Inputs must share one KP zodiac/ayanamsha profile. Node (Rahu/Ketu)
 * substitution/association is intentionally not inferred; callers must supply
 * an explicit, practitioner-reviewed node policy before enabling it.
 */
export function deriveKPSignificators({ planets, planetHouse, cuspOwnership }) {
  validateLongitudeMap(planets, "planets");
  if (!planetHouse || typeof planetHouse !== "object" || Array.isArray(planetHouse)) {
    throw new Error("planetHouse must map planet names to house numbers");
  }
  if (!cuspOwnership || typeof cuspOwnership !== "object" || Array.isArray(cuspOwnership)) {
    throw new Error("cuspOwnership must map house numbers to owner planet names");
  }
  const names = Object.keys(planets);
  for (const name of names) {
    const house = planetHouse[name];
    if (!Number.isInteger(house) || house < 1 || house > 12) {
      throw new Error("planetHouse must contain a house number 1..12 for " + name);
    }
  }
  for (let house = 1; house <= 12; house++) {
    if (typeof cuspOwnership[house] !== "string" || !names.includes(cuspOwnership[house])) {
      throw new Error("cuspOwnership must identify a supplied planet for house " + house);
    }
  }
  const kpPlanets = deriveKP({ planets, cusps: Object.fromEntries(Array.from({length:12},(_,i)=>[i+1,0])) }).planets;
  const inHouse = house => names.filter(name => planetHouse[name] === house);
  const inStarOf = lord => names.filter(name => kpPlanets[name].starLord === lord);
  const result = {};
  for (let house = 1; house <= 12; house++) {
    const occupants = inHouse(house);
    const owner = cuspOwnership[house];
    const step1 = [...new Set(occupants.flatMap(name => inStarOf(name)))];
    const step2 = occupants;
    const step3 = inStarOf(owner);
    const step4 = [owner];
    const steps = [step1, step2, step3, step4].map((planetsInStep, index) => ({
      step: index + 1, planets: [...planetsInStep]
    }));
    result[house] = {
      house, owner, occupants: [...occupants], steps,
      orderedPlanets: [...new Set(steps.flatMap(item => item.planets))],
      method: "Four-step KP profile: planet in star of occupant; occupant; planet in star of owner; owner. Rahu/Ketu policy not applied."
    };
  }
  return { system: "KP", calculationStatus: "FOUR_STEP_DERIVED_FROM_SUPPLIED_CHART_DATA", nodePolicy: "NOT_APPLIED_REQUIRES_PRACTITIONER_PROFILE", houses: result };
}


/**
 * Published planet-chain Four-Step Theory.
 * Node and conjunction associations are opt-in, separately named policies.
 * Rule reference: https://kpastrology.astrosage.com/kp-learning-home/related-systems/four-step-theory
 */
export const KP_FOUR_STEP_NODE_POLICIES = Object.freeze({
  NONE: "none",
  SIGN_LORD_AGENT: "sign_lord_agent"
});
export const KP_FOUR_STEP_CONJUNCTION_POLICIES = Object.freeze({
  NONE: "none",
  WITHIN_3_DEG_20_MIN: "within_3deg20"
});
export const KP_FOUR_STEP_CONJUNCTION_ORB_DEGREES = 3 + 20 / 60;

export function deriveKPFourStepTheory({
  planets,
  planetHouse,
  cuspOwnership,
  nodePolicy = KP_FOUR_STEP_NODE_POLICIES.NONE,
  conjunctionPolicy = KP_FOUR_STEP_CONJUNCTION_POLICIES.NONE
}) {
  validateLongitudeMap(planets, "planets");
  if (!planetHouse || typeof planetHouse !== "object" || Array.isArray(planetHouse)) {
    throw new Error("planetHouse must map planet names to house numbers");
  }
  if (!cuspOwnership || typeof cuspOwnership !== "object" || Array.isArray(cuspOwnership)) {
    throw new Error("cuspOwnership must map house numbers to owner planet names");
  }
  if (!Object.values(KP_FOUR_STEP_NODE_POLICIES).includes(nodePolicy)) {
    throw new Error("nodePolicy must be none or sign_lord_agent");
  }
  if (!Object.values(KP_FOUR_STEP_CONJUNCTION_POLICIES).includes(conjunctionPolicy)) {
    throw new Error("conjunctionPolicy must be none or within_3deg20");
  }

  const names = Object.keys(planets);
  for (const name of names) {
    if (!Number.isInteger(planetHouse[name]) || planetHouse[name] < 1 || planetHouse[name] > 12) {
      throw new Error("planetHouse must contain a house number 1..12 for " + name);
    }
  }
  for (let house = 1; house <= 12; house++) {
    if (typeof cuspOwnership[house] !== "string" || !names.includes(cuspOwnership[house])) {
      throw new Error("cuspOwnership must identify a supplied planet for house " + house);
    }
  }

  const kpPlanets = deriveKP({
    planets,
    cusps: Object.fromEntries(Array.from({ length: 12 }, (_, i) => [i + 1, 0]))
  }).planets;
  const occupants = Object.fromEntries(Array.from({ length: 12 }, (_, i) => {
    const house = i + 1;
    return [house, names.filter(name => planetHouse[name] === house)];
  }));
  const owned = Object.fromEntries(names.map(name => [
    name,
    Object.entries(cuspOwnership).filter(([, owner]) => owner === name).map(([house]) => Number(house))
  ]));
  const emptyHouses = new Set(Object.keys(occupants).filter(house => occupants[house].length === 0).map(Number));
  const inStarsOf = lord => names.filter(name => kpPlanets[name].starLord === lord);

  function ownRule(agent) {
    const residence = planetHouse[agent];
    const isInOwnStar = kpPlanets[agent].starLord === agent;
    const hasNoOtherPlanetInItsStar = inStarsOf(agent).every(name => name === agent);
    const residencePrimary = isInOwnStar || hasNoOtherPlanetInItsStar;
    const primary = residencePrimary ? [residence] : [];
    const secondary = residencePrimary ? [] : [residence];
    for (const house of owned[agent]) {
      if (residencePrimary && emptyHouses.has(house)) primary.push(house);
      else secondary.push(house);
    }
    const primarySet = new Set(primary);
    return {
      primary: [...primarySet],
      secondary: [...new Set(secondary)].filter(house => !primarySet.has(house))
    };
  }

  function starLordRule(agent) {
    const primary = [planetHouse[agent]];
    const secondary = [];
    for (const house of owned[agent]) {
      if (emptyHouses.has(house)) primary.push(house);
      else secondary.push(house);
    }
    const primarySet = new Set(primary);
    return {
      primary: [...primarySet],
      secondary: [...new Set(secondary)].filter(house => !primarySet.has(house))
    };
  }

  function conjunctionAgents(agent) {
    if (conjunctionPolicy === KP_FOUR_STEP_CONJUNCTION_POLICIES.NONE) return [];
    const longitude = Number(planets[agent]);
    return names.filter(other => {
      if (other === agent) return false;
      const delta = Math.abs(((Number(planets[other]) - longitude + 540) % 360) - 180);
      return delta <= KP_FOUR_STEP_CONJUNCTION_ORB_DEGREES + 1e-10;
    });
  }

  function nodeAgents(agent) {
    if (nodePolicy !== KP_FOUR_STEP_NODE_POLICIES.SIGN_LORD_AGENT) return [];
    if (agent !== "Rahu" && agent !== "Ketu") return [];
    const signLord = kpPlanets[agent].signLord;
    if (!names.includes(signLord)) {
      throw new Error("nodePolicy requires supplied sign lord " + signLord + " for " + agent);
    }
    return signLord !== agent ? [signLord] : [];
  }

  const results = {};
  for (const planet of names) {
    const starLord = kpPlanets[planet].starLord;
    const subLord = kpPlanets[planet].subLord;
    const subLordStarLord = kpPlanets[subLord]?.starLord;
    if (!names.includes(starLord) || !names.includes(subLord) || !names.includes(subLordStarLord)) {
      throw new Error("Four-Step chain requires supplied longitudes for every planet, star lord, sub lord and sub-lord star lord");
    }
    const chainAgents = [planet, starLord, subLord, subLordStarLord];
    const rules = [ownRule, starLordRule, ownRule, starLordRule];
    const steps = chainAgents.map((agent, index) => {
      const associated = [...new Set([
        ...nodeAgents(agent),
        ...conjunctionAgents(agent)
      ])].filter(name => name !== agent);
      const allAgents = [agent, ...associated];
      const primary = new Set();
      const secondary = new Set();
      for (const currentAgent of allAgents) {
        const strength = rules[index](currentAgent);
        strength.primary.forEach(house => primary.add(house));
        strength.secondary.forEach(house => secondary.add(house));
      }
      secondary.forEach(house => { if (primary.has(house)) secondary.delete(house); });
      return {
        step: index + 1,
        role: ["PLANET", "STAR_LORD", "SUB_LORD", "STAR_LORD_OF_SUB_LORD"][index],
        agent,
        associatedAgents: associated,
        primaryHouses: [...primary].sort((a, b) => a - b),
        secondaryHouses: [...secondary].sort((a, b) => a - b)
      };
    });
    results[planet] = {
      planet,
      chain: { planet, starLord, subLord, starLordOfSubLord: subLordStarLord },
      steps,
      primaryHouses: [...new Set(steps.flatMap(step => step.primaryHouses))].sort((a, b) => a - b),
      secondaryHouses: [...new Set(steps.flatMap(step => step.secondaryHouses))]
        .filter(house => !steps.some(step => step.primaryHouses.includes(house)))
        .sort((a, b) => a - b)
    };
  }
  return {
    system: "KP",
    method: "PUBLISHED_PLANET_CHAIN_FOUR_STEP_THEORY",
    calculationStatus: "FOUR_STEP_THEORY_DERIVED_FROM_SUPPLIED_CHART_DATA",
    sourceRuleProfile: "AstroSage/Sunil Gondhalekar published Four Step Theory",
    sourceUrl: "https://kpastrology.astrosage.com/kp-learning-home/related-systems/four-step-theory",
    nodePolicy,
    conjunctionPolicy,
    conjunctionOrbDegrees: conjunctionPolicy === KP_FOUR_STEP_CONJUNCTION_POLICIES.NONE
      ? null : KP_FOUR_STEP_CONJUNCTION_ORB_DEGREES,
    practitionerApproval: "PENDING",
    houses: results
  };
}
