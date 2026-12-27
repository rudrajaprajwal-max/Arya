import test from "node:test";
import assert from "node:assert/strict";
import { compareKPGoldenChart } from "./kp-reference-comparison.mjs";

const profile = {
  birthDate: "2000-01-01",
  localTime: "12:00:00",
  timezone: "Asia/Kolkata",
  utcDateTime: "2000-01-01T06:30:00Z",
  latitude: 22.5726,
  longitude: 88.3639,
  geocentric: true,
  ayanamsha: "Krishnamurti",
  nodeMode: "true",
  houseSystem: "Placidus"
};

function snapshot({ sun = 10, cusp1 = 5, starLord = "Ketu" } = {}) {
  return {
    profile: { ...profile },
    planets: {
      Sun: { longitude: sun, house: 1, starLord, subLord: "Venus", subSubLord: "Sun" },
      Moon: { longitude: 210, house: 7, starLord: "Saturn", subLord: "Mercury", subSubLord: "Moon" }
    },
    cusps: {
      1: { longitude: cusp1, starLord: "Mars", subLord: "Rahu", subSubLord: "Jupiter" },
      2: { longitude: 35, starLord: "Venus", subLord: "Ketu", subSubLord: "Saturn" }
    }
  };
}

test("Golden Chart comparator reports a complete profile and all matched positions/lords", () => {
  const result = compareKPGoldenChart({
    referenceName: "TARA",
    local: snapshot(),
    reference: snapshot(),
    toleranceArcseconds: 2
  });
  assert.equal(result.status, "MATCH_WITHIN_TOLERANCE");
  assert.equal(result.profile.status, "PROFILE_MATCH");
  assert.equal(result.planets.matched, 2);
  assert.equal(result.cusps.matched, 2);
  assert.equal(result.practitionerApproval, "PENDING");
});

test("Golden Chart comparator measures angular wrap-around in arcseconds", () => {
  const result = compareKPGoldenChart({
    referenceName: "Swiss Ephemeris",
    local: snapshot({ sun: 359.9999 }),
    reference: snapshot({ sun: 0.0001 }),
    toleranceArcseconds: 1
  });
  assert.equal(result.planets.points.find(point => point.name === "Sun").withinTolerance, true);
});

test("Golden Chart comparator flags planetary, cusp and KP lord differences", () => {
  const result = compareKPGoldenChart({
    referenceName: "KP Workbench",
    local: snapshot({ sun: 10, cusp1: 5, starLord: "Ketu" }),
    reference: snapshot({ sun: 10.01, cusp1: 5.02, starLord: "Venus" }),
    toleranceArcseconds: 2
  });
  assert.equal(result.status, "DATA_MISMATCH");
  assert.equal(result.planets.mismatched, 1);
  assert.equal(result.cusps.mismatched, 1);
  assert.deepEqual(result.planets.points.find(point => point.name === "Sun").lordDifferences, [
    { field: "starLord", local: "Ketu", reference: "Venus" }
  ]);
});

test("Golden Chart comparator never hides profile mismatches behind matching degrees", () => {
  const reference = snapshot();
  reference.profile.ayanamsha = "KP New";
  const result = compareKPGoldenChart({
    referenceName: "KP Workbench",
    local: snapshot(),
    reference,
    toleranceArcseconds: 2
  });
  assert.equal(result.status, "PROFILE_MISMATCH");
  assert.deepEqual(result.profile.differingFields.map(item => item.field), ["ayanamsha"]);
});

test("Golden Chart comparator marks missing calculation metadata as incomplete", () => {
  const reference = snapshot();
  delete reference.profile.utcDateTime;
  const result = compareKPGoldenChart({
    referenceName: "TARA",
    local: snapshot(),
    reference,
    toleranceArcseconds: 2
  });
  assert.equal(result.status, "PROFILE_INCOMPLETE");
  assert.deepEqual(result.profile.missingRequiredFields, ["utcDateTime"]);
});

test("Golden Chart comparator rejects invalid tolerance and missing snapshots", () => {
  assert.throws(() => compareKPGoldenChart({
    referenceName: "TARA", local: snapshot(), reference: snapshot(), toleranceArcseconds: -1
  }), /toleranceArcseconds/);
  assert.throws(() => compareKPGoldenChart({
    referenceName: "TARA", local: null, reference: snapshot()
  }), /snapshots/);
});


test("Golden Chart comparator requires an explicit tolerance instead of silently choosing one", () => {
  assert.throws(() => compareKPGoldenChart({
    referenceName: "TARA", local: snapshot(), reference: snapshot()
  }), /toleranceArcseconds/);
});


test("Golden Chart comparator flags missing KP lord levels even when both snapshots omit them", () => {
  const local = snapshot();
  const reference = snapshot();
  delete local.planets.Sun.subSubLord;
  delete reference.planets.Sun.subSubLord;
  const result = compareKPGoldenChart({
    referenceName: "TARA",
    local,
    reference,
    toleranceArcseconds: 2
  });
  const sun = result.planets.points.find(point => point.name === "Sun");
  assert.deepEqual(sun.missingLordFields, ["subSubLord"]);
  assert.equal(sun.status, "MISMATCH");
});


test("Golden Chart comparison leaves TARA significators non-comparable when the source omits them", () => {
  const result = compareKPGoldenChart({
    referenceName: "TARA",
    local: snapshot(),
    reference: snapshot(),
    toleranceArcseconds: 2
  });
  assert.equal(result.significators.status, "NOT_AVAILABLE");
  assert.equal(result.status, "MATCH_WITHIN_TOLERANCE");
});

test("Golden Chart comparison checks all four house-significator levels when both snapshots provide them", () => {
  const local = snapshot();
  const reference = snapshot();
  local.significators = { 1: { levels: [["A"], ["B"], ["C"], ["D"]] } };
  reference.significators = { 1: { levels: [["A"], ["B"], ["X"], ["D"]] } };
  const result = compareKPGoldenChart({
    referenceName: "KP Workbench",
    local,
    reference,
    toleranceArcseconds: 2
  });
  assert.equal(result.significators.status, "MISMATCH");
  assert.equal(result.significators.matchedLevels, 3);
  assert.equal(result.significators.mismatchedLevels, 1);
  assert.equal(result.status, "DATA_MISMATCH");
});


test("Golden Chart comparator detects planet house-placement differences", () => {
  const local = snapshot();
  const reference = snapshot();
  reference.planets.Sun.house = 2;
  const result = compareKPGoldenChart({
    referenceName: "TARA",
    local,
    reference,
    toleranceArcseconds: 2
  });
  const sun = result.planets.points.find(point => point.name === "Sun");
  assert.equal(sun.status, "MISMATCH");
  assert.deepEqual(sun.categoricalDifferences, [
    { field: "house", local: 1, reference: 2 }
  ]);
});
