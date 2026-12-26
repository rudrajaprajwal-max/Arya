// Reference comparison harness for independently captured KP Golden Chart snapshots.
// It compares data and profile metadata; it does not fetch or fabricate TARA/KP Workbench results.
const REQUIRED_PROFILE_FIELDS = [
  "birthDate", "localTime", "timezone", "utcDateTime",
  "latitude", "longitude", "geocentric", "ayanamsha",
  "nodeMode", "houseSystem"
];
const LORD_FIELDS = ["starLord", "subLord", "subSubLord"];

function angleDeltaArcseconds(a, b) {
  const delta = Math.abs((((Number(a) - Number(b)) % 360) + 540) % 360 - 180);
  return delta * 3600;
}

function compareProfile(local, reference) {
  const localProfile = local.profile || {};
  const referenceProfile = reference.profile || {};
  const missing = REQUIRED_PROFILE_FIELDS.filter(key =>
    localProfile[key] === undefined || localProfile[key] === null ||
    referenceProfile[key] === undefined || referenceProfile[key] === null
  );
  const differences = REQUIRED_PROFILE_FIELDS.filter(key =>
    localProfile[key] !== undefined && localProfile[key] !== null &&
    referenceProfile[key] !== undefined && referenceProfile[key] !== null &&
    String(localProfile[key]) !== String(referenceProfile[key])
  );
  return {
    status: missing.length ? "PROFILE_INCOMPLETE" :
      differences.length ? "PROFILE_MISMATCH" : "PROFILE_MATCH",
    missingRequiredFields: missing,
    differingFields: differences.map(key => ({
      field: key, local: localProfile[key], reference: referenceProfile[key]
    }))
  };
}

function comparePointMap(kind, localMap = {}, referenceMap = {}, toleranceArcseconds) {
  const names = [...new Set([...Object.keys(localMap), ...Object.keys(referenceMap)])].sort();
  const points = names.map(name => {
    const local = localMap[name];
    const reference = referenceMap[name];
    if (!local || !reference) {
      return { name, status: "MISSING", missingFrom: !local ? "local" : "reference" };
    }
    if (!Number.isFinite(Number(local.longitude)) || !Number.isFinite(Number(reference.longitude))) {
      throw new Error(kind + ' longitude must be finite for ' + name);
    }
    const deltaArcseconds = angleDeltaArcseconds(local.longitude, reference.longitude);
    const lordDifferences = LORD_FIELDS.filter(field =>
      local[field] !== undefined && reference[field] !== undefined &&
      local[field] !== reference[field]
    ).map(field => ({ field, local: local[field], reference: reference[field] }));
    const missingLordFields = LORD_FIELDS.filter(field =>
      local[field] === undefined || reference[field] === undefined
    );
    const categoryFields = kind === "planets" ? ["house"] : [];
    const categoricalDifferences = categoryFields.filter(field =>
      local[field] !== undefined && reference[field] !== undefined &&
      local[field] !== reference[field]
    ).map(field => ({ field, local: local[field], reference: reference[field] }));
    const missingCategoricalFields = categoryFields.filter(field =>
      local[field] === undefined || reference[field] === undefined
    );
    return {
      name,
      localLongitude: Number(local.longitude),
      referenceLongitude: Number(reference.longitude),
      deltaArcseconds: Math.round(deltaArcseconds * 1000) / 1000,
      withinTolerance: deltaArcseconds <= toleranceArcseconds,
      lordDifferences,
      missingLordFields,
      categoricalDifferences,
      missingCategoricalFields,
      status: deltaArcseconds <= toleranceArcseconds && lordDifferences.length === 0 &&
        missingLordFields.length === 0 && categoricalDifferences.length === 0 &&
        missingCategoricalFields.length === 0 ? "MATCH" : "MISMATCH"
    };
  });
  return {
    kind,
    count: points.length,
    matched: points.filter(point => point.status === "MATCH").length,
    mismatched: points.filter(point => point.status === "MISMATCH").length,
    missing: points.filter(point => point.status === "MISSING").length,
    points
  };
}

function compareSignificators(localSignificators, referenceSignificators) {
  if (!localSignificators && !referenceSignificators) {
    return { status: "NOT_AVAILABLE", note: "Neither snapshot supplies house significators." };
  }
  if (!referenceSignificators) {
    return { status: "NOT_AVAILABLE_IN_REFERENCE", note: "This reference source does not expose house significators." };
  }
  if (!localSignificators) {
    return { status: "NOT_AVAILABLE_LOCALLY", note: "Local snapshot does not supply house significators." };
  }
  const houses = [...new Set([
    ...Object.keys(localSignificators),
    ...Object.keys(referenceSignificators)
  ])].sort((a, b) => Number(a) - Number(b));
  const comparisons = [];
  for (const house of houses) {
    const localLevels = localSignificators[house]?.levels;
    const referenceLevels = referenceSignificators[house]?.levels;
    for (let level = 0; level < 4; level++) {
      const local = localLevels?.[level];
      const reference = referenceLevels?.[level];
      if (!local || !reference) {
        comparisons.push({
          house: Number(house), level: level + 1, status: "MISSING",
          missingFrom: !local ? "local" : "reference"
        });
        continue;
      }
      const localSet = [...new Set(local)].sort();
      const referenceSet = [...new Set(reference)].sort();
      comparisons.push({
        house: Number(house), level: level + 1,
        local: localSet, reference: referenceSet,
        status: JSON.stringify(localSet) === JSON.stringify(referenceSet) ? "MATCH" : "MISMATCH"
      });
    }
  }
  const mismatched = comparisons.filter(item => item.status === "MISMATCH").length;
  const missing = comparisons.filter(item => item.status === "MISSING").length;
  return {
    status: mismatched || missing ? "MISMATCH" : "MATCH",
    comparedLevels: comparisons.length,
    matchedLevels: comparisons.filter(item => item.status === "MATCH").length,
    mismatchedLevels: mismatched,
    missingLevels: missing,
    houses: comparisons
  };
}

export function compareKPGoldenChart({
  referenceName,
  local,
  reference,
  toleranceArcseconds
}) {
  if (!referenceName || typeof referenceName !== "string") {
    throw new Error("referenceName is required");
  }
  if (!local || !reference || typeof local !== "object" || typeof reference !== "object") {
    throw new Error("local and reference chart snapshots are required");
  }
  if (!Number.isFinite(toleranceArcseconds) || toleranceArcseconds < 0) {
    throw new Error("toleranceArcseconds must be a finite non-negative number");
  }
  const profile = compareProfile(local, reference);
  const planets = comparePointMap("planets", local.planets, reference.planets, toleranceArcseconds);
  const cusps = comparePointMap("cusps", local.cusps, reference.cusps, toleranceArcseconds);
  const significators = compareSignificators(local.significators, reference.significators);
  const dataMismatch = planets.mismatched + planets.missing + cusps.mismatched + cusps.missing > 0 ||
    significators.status === "MISMATCH";
  const status = profile.status !== "PROFILE_MATCH"
    ? profile.status
    : dataMismatch ? "DATA_MISMATCH" : "MATCH_WITHIN_TOLERANCE";
  return {
    referenceName,
    status,
    toleranceArcseconds,
    profile,
    planets,
    cusps,
    significators,
    evidenceStatus: "REQUIRES_CAPTURED_EXTERNAL_REFERENCE",
    practitionerApproval: "PENDING"
  };
}

export const kpGoldenChartRequiredProfileFields = [...REQUIRED_PROFILE_FIELDS];
