// Full Vimshottari period generator (MD/AD/PD/SD/Prana) using Moon's sidereal longitude.
// All periods use a configurable year length. Dates are UTC ISO timestamps; callers must
// convert display dates using the chart's timezone. This is a deterministic traditional model.
export const VIMSHOTTARI_LORDS = [
  { lord:"Ketu", years:7 }, { lord:"Venus", years:20 }, { lord:"Sun", years:6 },
  { lord:"Moon", years:10 }, { lord:"Mars", years:7 }, { lord:"Rahu", years:18 },
  { lord:"Jupiter", years:16 }, { lord:"Saturn", years:19 }, { lord:"Mercury", years:17 }
];
export const VIMSHOTTARI_TOTAL_YEARS = 120;
const NAKSHATRA_DEGREES = 360/27;
const MS_PER_DAY=86400000;
const DEFAULT_YEAR_DAYS=365.2425;
const norm=x=>((Number(x)%360)+360)%360;
const round=x=>Math.round(x*1e8)/1e8;
const addDays=(date,days)=>new Date(date.getTime()+days*MS_PER_DAY);
const lordIndex=name=>VIMSHOTTARI_LORDS.findIndex(x=>x.lord===name);
function validDate(value) {
 const d=value instanceof Date?new Date(value):new Date(value);
 if(!Number.isFinite(d.getTime())) throw new Error("birthDateTime must be a valid ISO date/time");
 return d;
}
function sequence(startLord) {
 const start=lordIndex(startLord);
 if(start<0) throw new Error("Unknown Vimshottari lord: "+startLord);
 return Array.from({length:9},(_,i)=>VIMSHOTTARI_LORDS[(start+i)%9]);
}
function periodTree(startDate,durationDays,startLord,depth,maxDepth,path=[],yearDays=DEFAULT_YEAR_DAYS) {
 const seq=sequence(startLord); let cursor=new Date(startDate);
 return seq.map((entry,index)=>{
   const days=durationDays*entry.years/VIMSHOTTARI_TOTAL_YEARS;
   const end= index===8 ? addDays(startDate,durationDays) : addDays(cursor,days);
   const node={level:depth,lord:entry.lord,startUtc:cursor.toISOString(),endUtc:end.toISOString(),durationDays:round((end-cursor)/MS_PER_DAY),durationYears:round((end-cursor)/MS_PER_DAY/yearDays),path:[...path,entry.lord]};
   if(depth<maxDepth) node.children=periodTree(cursor,(end-cursor)/MS_PER_DAY,entry.lord,depth+1,maxDepth,node.path,yearDays);
   cursor=end;
   return node;
 });
}
function flatten(nodes,out=[]) { for(const n of nodes){const {children,...item}=n;out.push(item);if(children)flatten(children,out);}return out; }
function activeAt(nodes,instant) {
 for(const n of nodes) if(instant>=new Date(n.startUtc)&&instant<new Date(n.endUtc)) return n;
 return null;
}
function resolveActivePath(nodes,instant,maxDepth,yearDays=DEFAULT_YEAR_DAYS) {
 const result=[]; let candidates=nodes;
 while(result.length<maxDepth) {
  const n=activeAt(candidates,instant); if(!n)break;
  const {children,...item}=n; result.push(item);
  if(children) candidates=children;
  else if(result.length<maxDepth) candidates=periodTree(new Date(n.startUtc),n.durationDays,n.lord,n.level+1,maxDepth,n.path,yearDays);
 }
 return result;
}
export function calculateVimshottari({moonLongitude,birthDateTime,yearDays=DEFAULT_YEAR_DAYS,levels=5,untilYears=120}) {
 if(!Number.isFinite(moonLongitude)||moonLongitude<0||moonLongitude>=360) throw new Error("moonLongitude must be sidereal degrees in [0,360)");
 if(!Number.isFinite(yearDays)||yearDays<360||yearDays>366) throw new Error("yearDays must be between 360 and 366");
 if(!Number.isInteger(levels)||levels<1||levels>5) throw new Error("levels must be an integer from 1 to 5");
 if(!Number.isFinite(untilYears)||untilYears<=0||untilYears>360) throw new Error("untilYears must be >0 and <=360");
 const birth=validDate(birthDateTime);
 const nakIndex=Math.floor(moonLongitude/NAKSHATRA_DEGREES);
 const within=moonLongitude-nakIndex*NAKSHATRA_DEGREES;
 const fractionElapsed=within/NAKSHATRA_DEGREES;
 const mdLord=VIMSHOTTARI_LORDS[nakIndex%9];
 const balanceYears=mdLord.years*(1-fractionElapsed);
 const elapsedYears=mdLord.years*fractionElapsed;
 const mdStart=addDays(birth,-elapsedYears*yearDays);
 const horizon=addDays(birth,untilYears*yearDays);

 // Build successive MDs from birth-MD start until requested horizon, preserving exact sequence.
 const mahadashas=[];let cursor=mdStart;let idx=lordIndex(mdLord.lord);
 for(let guard=0;guard<30 && cursor<horizon;guard++){
   const entry=VIMSHOTTARI_LORDS[idx],days=entry.years*yearDays,end=addDays(cursor,days);
   const clippedStart=cursor<birth?birth:cursor;
   if(end>birth) {
     const item={level:1,lord:entry.lord,startUtc:cursor.toISOString(),endUtc:end.toISOString(),durationDays:round(days),durationYears:entry.years,path:[entry.lord]};
     if(levels>1)item.children=periodTree(cursor,days,entry.lord,2,Math.min(levels,2),item.path,yearDays);
     mahadashas.push(item);
   }
   cursor=end;idx=(idx+1)%9;
 }
 const active=resolveActivePath(mahadashas,birth,levels,yearDays);
 const timeline=flatten(mahadashas);
 const activeAtBirth=active;
 return {
  system:"VIMSHOTTARI",calculationStatus:"CALCULATED_FROM_SUPPLIED_SIDEREAL_MOON_LONGITUDE",
  moonLongitude:round(moonLongitude),nakshatraNumber:nakIndex+1,nakshatraLord:mdLord.lord,
  nakshatraElapsedFraction:round(fractionElapsed),birthMahadasha:mdLord.lord,
  birthMahadashaTotalYears:mdLord.years,balanceAtBirthYears:round(balanceYears),
  mahadashaStartUtc:mdStart.toISOString(),birthDateTimeUtc:birth.toISOString(),
  yearConvention:{days:yearDays,label:yearDays===DEFAULT_YEAR_DAYS?"365.2425-day year":"custom day-year convention"},
  coverageEndUtc:horizon.toISOString(),
  levels:["Mahadasha","Antardasha","Pratyantardasha","Sookshma","Prana"].slice(0,levels),
  activeAtBirth,mahadashas,
  periods:timeline,
  note:"The first Mahadasha began before birth when applicable. Sub-periods are proportional Vimshottari divisions. Cross-check ayanamsha, Moon longitude, year convention and boundary rounding against the practitioner's reference software."
 };
}
export function getActiveVimshottari(dasha,atDateTime) {
 const instant=validDate(atDateTime);
 const coverageEnd=dasha.coverageEndUtc ? validDate(dasha.coverageEndUtc) : null;
 if(coverageEnd && instant>=coverageEnd) return {atUtc:instant.toISOString(),active:[],complete:false,rangeStatus:"OUTSIDE_CALCULATED_HORIZON"};
 const path=resolveActivePath(dasha.mahadashas,instant,dasha.levels.length,dasha.yearConvention?.days ?? DEFAULT_YEAR_DAYS);
 return {atUtc:instant.toISOString(),active:path,complete:path.length===dasha.levels.length,rangeStatus:path.length?"WITHIN_CALCULATED_HORIZON":"OUTSIDE_DASHA_RANGE"};
}
export function predictVimshottari({dasha,significators,topic,atDateTime}) {
 if(!dasha?.mahadashas||!Array.isArray(dasha.levels))throw new Error("A calculated Vimshottari tree is required");
 if(!significators||typeof significators!=="object")throw new Error("planet significators are required");
 const active=getActiveVimshottari(dasha,atDateTime);
 if(!active.active.length) return {calculationStatus:"OUTSIDE_DASHA_RANGE",active};
 const positive=topic?.supportiveHouses||[],caution=topic?.cautionHouses||[];
 const layers=active.active.map(period=>{
   const houses=significators[period.lord]?.houses||[];
   return {level:period.level,lord:period.lord,houses,supportive:houses.filter(h=>positive.includes(h)),challenging:houses.filter(h=>caution.includes(h))};
 });
 const supporting=layers.filter(x=>x.supportive.length),challenging=layers.filter(x=>x.challenging.length);
 return {calculationStatus:"INTERPRETATION_FROM_SUPPLIED_SIGNIFICATORS",active,topic:topic?.label||"Unspecified",
  layers,supportingLayers:supporting.map(x=>x.level),challengingLayers:challenging.map(x=>x.level),
  interpretation:supporting.length&&!challenging.length?"The active Dasha layers supplied have supportive house links for this topic.":challenging.length&&!supporting.length?"The active Dasha layers supplied have challenging house links for this topic.":"The active Dasha layers contain mixed or insufficient testimony.",
  caveat:"Dasha activation is a timing layer, not proof of event promise. Read it with the natal promise, relevant cusp sub-lord, full significator hierarchy and transit confirmation. No certainty or probability is inferred."
 };
}
