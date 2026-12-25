// Separate Parashari graha-drishti and Jaimini rashi-drishti profiles.
// Inputs are already-calculated sidereal longitudes; no ephemeris is computed here.
const SIGNS = ["Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces"];
const MODALITY = ["movable","fixed","dual","movable","fixed","dual","movable","fixed","dual","movable","fixed","dual"];
const norm = x => ((Number(x)%360)+360)%360;
const signIndex = x => Math.floor(norm(x)/30);
const withinSign = x => norm(x)%30;
const PLANET_ASPECT_OFFSETS = Object.freeze({
  Sun:[7], Moon:[7], Mercury:[7], Venus:[7],
  Mars:[4,7,8], Jupiter:[5,7,9], Saturn:[3,7,10]
});
const KARAKA_NAMES_8 = ["Atmakaraka","Amatyakaraka","Bhratrikaraka","Matrikaraka","Pitrikaraka","Putrakaraka","Gnatikaraka","Darakaraka"];
function validatePlanets(planets) {
  if (!planets || typeof planets !== "object" || Array.isArray(planets)) throw new Error("planets must be a named longitude object");
  for (const [name,value] of Object.entries(planets)) if (!name.trim() || !Number.isFinite(value) || value<0 || value>=360) throw new Error("Invalid sidereal longitude for "+name+"; expected [0,360)");
}
export function deriveParashariGrahaDrishti({planets,includeNodes=false}={}) {
  validatePlanets(planets);
  const aspects=[];
  for (const [planet,longitude] of Object.entries(planets)) {
    if (["Rahu","Ketu"].includes(planet) && !includeNodes) continue;
    const offsets=PLANET_ASPECT_OFFSETS[planet] || (includeNodes && ["Rahu","Ketu"].includes(planet) ? [7] : [7]);
    for (const offset of offsets) {
      const target=(signIndex(longitude)+offset-1)%12;
      aspects.push({planet,fromSign:SIGNS[signIndex(longitude)],targetSign:SIGNS[target],targetSignNumber:target+1,houseOffset:offset,rule:offset===7?"all-graha-seventh-aspect":planet+"-special-aspect"});
    }
  }
  return {system:"PARASHARI",profile:"graha-drishti-classical-basic-v1",calculationStatus:"DERIVED_FROM_SUPPLIED_SIDEREAL_LONGITUDES",aspects,settings:{includeNodes,aspectModel:"sign-based whole-sign offsets; exact degree strength not calculated"},sourceRefs:["BPHS chapter 26, verses 2-5 (edition numbering varies)"],verificationStatus:"source-referenced; independent practitioner review required"};
}
export function deriveJaiminiRashiDrishti({planets}={}) {
  validatePlanets(planets);
  const signs=Array.from({length:12},(_,i)=>i);
  const aspects=[];
  for (const from of signs) {
    const targets=signs.filter(to=>{
      if (from===to) return false;
      const a=MODALITY[from], b=MODALITY[to];
      if (a==="movable") return b==="fixed" && to!==(from+1)%12;
      if (a==="fixed") return b==="movable" && to!==(from+11)%12;
      return b==="dual";
    });
    for (const to of targets) aspects.push({fromSign:SIGNS[from],targetSign:SIGNS[to],fromSignNumber:from+1,targetSignNumber:to+1,rule:MODALITY[from]+"-sign-to-"+MODALITY[to]+"-sign"});
  }
  const placements=Object.entries(planets).map(([planet,longitude])=>({planet,sign:SIGNS[signIndex(longitude)],signNumber:signIndex(longitude)+1,degreeInSign:Math.round(withinSign(longitude)*1e6)/1e6}));
  return {system:"JAIMINI",profile:"rashi-drishti-v1",calculationStatus:"DERIVED_FROM_SUPPLIED_SIDEREAL_LONGITUDES",signAspects:aspects,planetPlacements:placements,verificationStatus:"source-referenced; practitioner lineage review required",note:"Rashi drishti is sign-to-sign; it is not Parashari graha drishti."};
}
export function deriveJaiminiCharaKarakas({planets,scheme="eight-karaka"}={}) {
  validatePlanets(planets);
  if (!["eight-karaka","seven-karaka"].includes(scheme)) throw new Error("scheme must be eight-karaka or seven-karaka");
  const names=Object.keys(planets).filter(name=>["Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn"].includes(name));
  if (scheme==="eight-karaka" && Object.hasOwn(planets,"Rahu")) names.push("Rahu");
  if (names.length < (scheme==="eight-karaka"?8:7)) throw new Error("Insufficient graha longitudes for selected Chara Karaka scheme");
  const ranked=names.map(planet=>({planet,degree:withinSign(planets[planet]),rankDegree:planet==="Rahu"?30-withinSign(planets[planet]):withinSign(planets[planet]),rahuReverse:planet==="Rahu"}))
    .sort((a,b)=>b.rankDegree-a.rankDegree || a.planet.localeCompare(b.planet));
  const labels=scheme==="eight-karaka"?KARAKA_NAMES_8:["Atmakaraka","Amatyakaraka","Bhratrikaraka","Matrikaraka","Putrakaraka","Gnatikaraka","Darakaraka"];
  return {system:"JAIMINI",profile:"chara-karaka-"+scheme+"-v1",calculationStatus:"DERIVED_FROM_SUPPLIED_SIDEREAL_LONGITUDES",scheme,karakas:ranked.slice(0,labels.length).map((p,i)=>({...p,karaka:labels[i]})),verificationStatus:"scheme-specific; tie-break and lineage review required",note:"Eight-karaka and seven-karaka traditions differ. Rahu is ranked by 30° minus its degree within sign in this declared profile. Exact ties require practitioner adjudication."};
}
