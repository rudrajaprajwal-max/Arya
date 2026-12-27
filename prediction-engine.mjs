// Transparent, practitioner-reviewable prediction and remedy scaffolding.
// This module does not invent chart data. It evaluates only supplied KP significations
// and explicit event-house profiles; conclusions are traditional indicators, not certainties.
const EVENT_PROFILES = {
  marriage: { houses:[2,7,11], caution:[1,6,10], cusp:7, label:"Marriage / committed partnership" },
  relationship: { houses:[5,7,11], caution:[1,6,10], cusp:7, label:"Relationship development" },
  career: { houses:[2,6,10,11], caution:[5,8,12], cusp:10, label:"Career / employment" },
  business: { houses:[2,7,10,11], caution:[5,8,12], cusp:10, label:"Business / independent work" },
  finance: { houses:[2,6,10,11], caution:[5,8,12], cusp:2, label:"Income / financial improvement" },
  property: { houses:[4,11,12], caution:[6,8,10], cusp:4, label:"Property / residence" },
  education: { houses:[4,5,9,11], caution:[6,8,12], cusp:4, label:"Education / learning" },
  children: { houses:[2,5,11], caution:[1,4,10], cusp:5, label:"Children / progeny" },
  travel: { houses:[3,9,12], caution:[4,8], cusp:9, label:"Travel / relocation" },
  health: { houses:[1,5,11], caution:[6,8,12], cusp:1, label:"Wellbeing (non-medical astrological reflection)" }
};
const REMEDIES = {
  marriage: ["সম্পর্কে স্পষ্ট যোগাযোগ ও পারস্পরিক সম্মতি বজায় রাখুন।","শুক্রবার কৃতজ্ঞতা/মৈত্রীভিত্তিক সেবা বা দান করতে পারেন—এটি ঐতিহ্যগত আধ্যাত্মিক অনুশীলন, ফলের নিশ্চয়তা নয়।"],
  relationship: ["সক্রিয়ভাবে শোনা, সীমারেখা ও সম্মান বজায় রাখুন।","শুক্রবার শান্ত প্রার্থনা/ধ্যান বা সেবামূলক কাজ ঐচ্ছিকভাবে করতে পারেন।"],
  career: ["প্রতি সপ্তাহে দক্ষতা উন্নয়ন, আবেদন/ক্লায়েন্ট যোগাযোগ ও ফলো-আপের পরিমাপযোগ্য লক্ষ্য নিন।","শনিবার শ্রমজীবী/প্রয়োজনীয় ব্যক্তিকে বাস্তব সহায়তা ঐচ্ছিক ঐতিহ্যগত অনুশীলন হতে পারে।"],
  business: ["সাপ্তাহিক বিক্রয়-লক্ষ্য, অফার, লিড-ফলোআপ ও নগদ প্রবাহ লিখে পর্যালোচনা করুন।","শনিবার সেবামূলক দান ঐচ্ছিক; ব্যবসায়িক সিদ্ধান্তের বিকল্প নয়।"],
  finance: ["বাজেট, EMI, বকেয়া ও নগদ প্রবাহ লিখিতভাবে পর্যালোচনা করুন; উচ্চ-ঝুঁকির জল্পনা এড়িয়ে চলুন।","দান/প্রার্থনা কেবল সামর্থ্য অনুযায়ী ঐচ্ছিক অনুশীলন।"],
  property: ["আইনি নথি, মালিকানা, ঋণ ও নির্মাণ-সংক্রান্ত বিষয় বিশেষজ্ঞ দিয়ে যাচাই করুন।","বৃহস্পতিবার কৃতজ্ঞতা/প্রার্থনা ঐচ্ছিক ঐতিহ্যগত অনুশীলন হতে পারে।"],
  education: ["নিয়মিত পড়াশোনার সময়সূচি, পুনরাবৃত্তি ও মক-টেস্ট পরিকল্পনা করুন।","বৃহস্পতিবার বই/শিক্ষাসামগ্রী দান ঐচ্ছিক সেবা হতে পারে।"],
  children: ["পরিবার-সম্পর্কিত বিষয়ে চিকিৎসক/বিশেষজ্ঞের পরামর্শকে অগ্রাধিকার দিন; জ্যোতিষ দিয়ে উর্বরতা বা গর্ভধারণ নিশ্চিত করা যায় না।","মানসিক শান্তির জন্য প্রার্থনা/ধ্যান ঐচ্ছিক হতে পারে।"],
  travel: ["ভ্রমণের নথি, বাজেট, নিরাপত্তা ও বিকল্প পরিকল্পনা আগে যাচাই করুন।","ঐচ্ছিকভাবে প্রার্থনা বা দান করতে পারেন।"],
  health: ["এটি চিকিৎসা-নির্ণয় নয়; উপসর্গ থাকলে যোগ্য চিকিৎসকের পরামর্শ নিন এবং চিকিৎসা/ওষুধ বন্ধ করবেন না।","শ্বাস-প্রশ্বাসভিত্তিক আরামদায়ক ধ্যান ঐচ্ছিক; অস্বস্তি হলে বন্ধ করুন।"]
};
const uniq = xs => [...new Set(xs)];
function validateHouseList(xs, name) {
  if (!Array.isArray(xs) || xs.some(x => !Number.isInteger(x) || x < 1 || x > 12)) throw new Error(name+" must be an array of house numbers 1-12");
  return uniq(xs);
}
function validateSignificatorMap(significators) {
  if (!significators || typeof significators !== "object" || Array.isArray(significators)) {
    throw new Error("significators map is required");
  }
  for (const [planet, item] of Object.entries(significators)) {
    if (!item || typeof item !== "object" || !Array.isArray(item.houses)) {
      throw new Error("Significator houses[] are required for " + planet);
    }
    validateHouseList(item.houses, "significators." + planet + ".houses");
  }
  return significators;
}
function validateDashaPlanets(names, significators) {
  if (names == null) return [];
  if (!Array.isArray(names) || names.some(name => typeof name !== "string" || !name.trim())) {
    throw new Error("dashaPlanets must be an array of non-empty planet names");
  }
  for (const name of names) {
    if (!significators[name]) throw new Error("Significator data for Dasha planet is missing: " + name);
  }
  return uniq(names);
}
function normalizePlanetMap(planets) {
  if (!planets || typeof planets !== "object" || Array.isArray(planets)) throw new Error("planets must be a named object");
  for (const [name,p] of Object.entries(planets)) {
    if (!p || typeof p !== "object" || !Number.isInteger(p.house) || p.house<1 || p.house>12 || !Array.isArray(p.ownedHouses) || p.ownedHouses.some(h=>!Number.isInteger(h)||h<1||h>12) || typeof p.starLord!=="string" || !p.starLord.trim()) {
      throw new Error("Each planet needs house, ownedHouses[], and starLord: "+name);
    }
  }
  return planets;
}
// Standard four-fold KP significator order, shown explicitly for practitioner audit:
// 1) planet in the star of an occupant; 2) occupant itself;
// 3) planet in the star of a house owner; 4) house owner.
export function deriveKPSignificators({planets}) {
  normalizePlanetMap(planets);
  const result={};
  for (const [name,p] of Object.entries(planets)) {
    const star = planets[p.starLord];
    const houses=[];
    const evidence=[];
    if (star) {
      if (star.house) { houses.push(star.house); evidence.push({house:star.house,level:1,rule:"planet-in-star-of-occupant",via:p.starLord}); }
      for (const h of star.ownedHouses||[]) { houses.push(h); evidence.push({house:h,level:3,rule:"planet-in-star-of-house-owner",via:p.starLord}); }
    }
    houses.push(p.house); evidence.push({house:p.house,level:2,rule:"planet-occupies-house",via:name});
    for (const h of p.ownedHouses) { houses.push(h); evidence.push({house:h,level:4,rule:"planet-owns-house",via:name}); }
    result[name]={houses:uniq(houses),evidence:evidence.sort((a,b)=>a.level-b.level)};
  }
  return {system:"KP",method:"four-fold significators",calculationStatus:"DERIVED_FROM_SUPPLIED_PLANET_HOUSE_DATA",planets:result,
    note:"Rule profile is explicit and configurable by practitioner. Occupant/star-lord data must be generated from a validated KP chart; no ephemeris calculation occurs here."};
}
export function evaluateKPPrediction(input) {
  const profile=EVENT_PROFILES[input?.topic];
  if (!profile) throw new Error("Unsupported topic. Choose: "+Object.keys(EVENT_PROFILES).join(", "));
  const significators=validateSignificatorMap(input.significators);
  const positive=validateHouseList(input.supportiveHouses||profile.houses,"supportiveHouses");
  const caution=validateHouseList(input.cautionHouses||profile.caution,"cautionHouses");
  const cuspNumber=input.cuspNumber??profile.cusp;
  if (!Number.isInteger(cuspNumber)||cuspNumber<1||cuspNumber>12) throw new Error("cuspNumber must be 1-12");
  const cusp=input.cusp;
  if (!cusp || typeof cusp.subLord!=="string" || !cusp.subLord.trim()) throw new Error("cusp.subLord is required");
  const cuspSig=significators[cusp.subLord];
  if (!cuspSig || !Array.isArray(cuspSig.houses)) throw new Error("Significator data for cusp sub-lord is missing");
  const linked=uniq(cuspSig.houses);
  const favourable=linked.filter(h=>positive.includes(h));
  const adverse=linked.filter(h=>caution.includes(h));
  const dasha=validateDashaPlanets(input.dashaPlanets, significators);
  const dashaLinks=dasha.map(name=>({planet:name,houses:significators[name]?.houses||[],supports:(significators[name]?.houses||[]).some(h=>positive.includes(h))}));
  const score=favourable.length-adverse.length;
  let verdict="MIXED_OR_INSUFFICIENT";
  if (favourable.length && !adverse.length) verdict="SUPPORTIVE_INDICATION";
  else if (adverse.length && !favourable.length) verdict="CHALLENGING_INDICATION";
  else if (favourable.length>adverse.length) verdict="MORE_SUPPORTIVE_THAN_CHALLENGING";
  else if (adverse.length>favourable.length) verdict="MORE_CHALLENGING_THAN_SUPPORTIVE";
  return {
    system:"KP",topic:input.topic,topicLabel:profile.label,cuspNumber,
    verdict,score,confidence:"NOT_SCORED — practitioner review required",
    evidence:{cuspSubLord:cusp.subLord,significatorHouses:linked,supportiveHouses:positive,supportiveLinks:favourable,cautionHouses:caution,cautionLinks:adverse,dashaLinks},
    interpretation:"This is a transparent rule-based indication from the supplied significator-house links, not a guaranteed event prediction. Confirm the full KP rule profile, cusp chain, Dasha-Bhukti-Antara and transit separately; assess contradictory testimony before advising a client.",
    timingStatus:dasha.length?"DASHA_INPUT_REVIEW_REQUIRED":"NOT_ASSESSED — no active Dasha-Bhukti-Antara supplied",
    remedies:{type:"practical + optional traditional reflection",items:REMEDIES[input.topic],restrictions:["No guaranteed result.","No gemstone, expensive ritual, fasting or medical remedy is prescribed by this engine.","Practitioner must review suitability, consent, culture and affordability."]}
  };
}

export function evaluateKPLifePromise(input) {
 const profile=EVENT_PROFILES[input?.topic];
 if(!profile)throw new Error("Unsupported topic. Choose: "+Object.keys(EVENT_PROFILES).join(", "));
 const cuspNumber=input.cuspNumber??profile.cusp;
 if(!Number.isInteger(cuspNumber)||cuspNumber<1||cuspNumber>12)throw new Error("cuspNumber must be 1-12");
 const cusp=input.cusp;
 if(!cusp||typeof cusp.starLord!=="string"||typeof cusp.subLord!=="string")throw new Error("cusp.starLord and cusp.subLord are required");
 const significators=validateSignificatorMap(input.significators);
 const supportive=validateHouseList(input.supportiveHouses||profile.houses,"supportiveHouses");
 const caution=validateHouseList(input.cautionHouses||profile.caution,"cautionHouses");
 const chain=[{role:"cusp star lord",planet:cusp.starLord},{role:"cusp sub lord",planet:cusp.subLord}];
 if(cusp.subSubLord)chain.push({role:"cusp sub-sub lord",planet:cusp.subSubLord});
 const layers=chain.map(item=>{
   const houses=significators[item.planet]?.houses;
   if(!Array.isArray(houses))throw new Error("Missing significator houses for "+item.planet);
   return {...item,houses:uniq(houses),supportive:uniq(houses).filter(h=>supportive.includes(h)),challenging:uniq(houses).filter(h=>caution.includes(h))};
 });
 const sub=layers.find(x=>x.role==="cusp sub lord");
 const support=sub.supportive.length>0, denial=sub.challenging.length>0;
 let promise="MIXED_OR_UNCLEAR";
 if(support&&!denial)promise="SUPPORTIVE_PROMISE_INDICATION";
 else if(denial&&!support)promise="CHALLENGING_OR_DENIAL_INDICATION";
 else if(support&&denial)promise="MIXED_PROMISE_INDICATION";
 const corroborating=layers.slice(0,1).some(x=>x.supportive.length>0);
 const conflicting=layers.some(x=>x.challenging.length>0);
 return {
  system:"KP",analysisType:"LIFE_PROMISE",topic:input.topic,topicLabel:profile.label,cuspNumber,
  promise,primaryJudge:"Cusp sub-lord",supportiveHouses:supportive,challengingHouses:caution,
  evidence:{cuspChain:layers,cuspSubLordSupports:support,cuspSubLordHasChallengingLinks:denial,starLordCorroborates:corroborating,anyConflictingTestimony:conflicting},
  interpretation:promise==="SUPPORTIVE_PROMISE_INDICATION"?"The supplied cusp sub-lord significations connect with the selected event houses and show a supportive traditional KP promise indication.":promise==="CHALLENGING_OR_DENIAL_INDICATION"?"The supplied cusp sub-lord significations connect with the selected caution houses and show a challenging traditional KP indication.":"The supplied cusp chain contains mixed or insufficient testimony; do not force a yes/no conclusion.",
  timing:{status:"NOT_ASSESSED",required:["Full Vimshottari MD-AD-PD-Sookshma-Prana activation","Transit confirmation","Birth-time and cusp accuracy review"]},
  remedies:{type:"practical + optional traditional reflection",items:REMEDIES[input.topic],restrictions:["Remedies do not change or prove the natal promise.","No guaranteed outcome or mandatory purchase.","Practitioner review and client consent required."]},
  caveat:"This is an auditable rule-profile implementation, not a complete universal KP judgement. House mappings and significator hierarchy can vary by practitioner/school. Supply validated chart-derived significators and document the chosen KP convention."
};
}

export const predictionTopics=Object.keys(EVENT_PROFILES);
