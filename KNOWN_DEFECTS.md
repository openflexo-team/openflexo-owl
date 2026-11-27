# openflexo-owl — Known defects

Bugs of openflexo-owl that are known and not fixed yet. Each entry says what is verified, how to reproduce it, and what is fixed or
not. Features and evolutions go to `BACKLOG.md`, not here.

Identifiers are stable and never reused: `OWL-D-<n>`. Reference them from commits and from other entries.

Status legend: `TODO` · `IN PROGRESS` · `BLOCKED` · `DONE` · `DEFERRED`.

Fixed defects are moved to [`FIXED_DEFECTS.md`](./FIXED_DEFECTS.md) once their status is `DONE`.

---

## User-interface tests

### OWL-D-2 — `TestFIBOWLClassSelector.selectRootClass` fails when a display is available  ·  `TODO`

**GitHub:** [openflexo-team/openflexo-owl#3](https://github.com/openflexo-team/openflexo-owl/issues/3)

**Symptom.** In `owl-ta-ui`, once the UI tests really run (with a display), 47 of the 48 tests of the module pass and
`TestFIBOWLClassSelector.selectRootClass` fails on its second assertion (line 193):
`assertEquals(obm.getRoots().get(0), collection)`. After `selector.setRootClass(collection)` the browser model holds one root (line 192
passes), but it is not `collection`.

**What is verified.** Seen on the Jenkins job `openflexo-owl-release` build #1 (2026-10-16), whose release job had an Xvnc display.
Before that date the daily job `openflexo-owl-2.99` had no display: every UI test of the module failed in `classMethod` with
`HeadlessException` (16 tests), the build staying blue because the build plugin ignores test failures. Not reproduced locally, not
investigated: whether the code or the test is at fault is unknown.

**To reproduce.** With a display, from the `openflexo-dev` composite:
`./gradlew :openflexo-owl:owl-ta-ui:cleanUiTest :openflexo-owl:owl-ta-ui:uiTest --tests '*TestFIBOWLClassSelector'`.

**Consequence for the 2.99 release.** The release job `openflexo-owl-release` runs the `test` task, so the UI tests of this module were not
executed for the release (tracked as `JENKINS-D-6` in the Jenkins backlog).

## FML

### OWL-D-3 — `SelectUniqueOWLIndividual` is declared under the FML name of `SelectOWLIndividual`  ·  `TODO`

**GitHub:** [openflexo-team/openflexo-owl#7](https://github.com/openflexo-team/openflexo-owl/issues/7)

**Symptom.** `SelectUniqueOWLIndividual` carries `@FML("SelectOWLIndividual")`, the name of `SelectOWLIndividual`, and both are
declared on `OWLModelSlot` (`@DeclareFetchRequests`). So the FML name `SelectUniqueOWLIndividual` does not exist, and
`SelectOWLIndividual` names two fetch requests.

**What is verified (2026-11-26, read).** `SelectUniqueOWLIndividual.java` and `SelectOWLIndividual.java` (`@FML`), `OWLModelSlot.java`
(declaration). Not run: which of the two the parser picks for `SelectOWLIndividual`.

**Direction.** `@FML("SelectUniqueOWLIndividual")`, with a script that selects a unique individual.

### OWL-D-4 — OWLConcept.setPropertyValue ignores a literal that is not a String, and strips the datatype of a String  ·  `TODO`

**GitHub:** [openflexo-team/openflexo-owl#6](https://github.com/openflexo-team/openflexo-owl/issues/6)

**Symptom.** On `MainThruster001_mass_value` of the MoM Challenge `catalogue.owl` (a `vim4:hasDoubleNumber` literal of type `xsd:double`, value 85.0), `setPropertyValue(hasDoubleNumber, Double.valueOf(95.0))` changes nothing: the value stays 85.0 and no error is raised. `setPropertyValue(hasDoubleNumber, "96.0")` writes the value, but as a `String`: the `xsd:double` datatype is lost.

**What is verified.** By execution, 2026-11-26, a JUnit probe on the workspace of `openflexo-integration-tests/mom-challenge`: before `85.0 (Double)`, after the Double `85.0`, after the String `96.0 (String)`.

**To reproduce.** Load an ontology holding a typed data property statement, then `individual.setPropertyValue(dataProperty, Double.valueOf(95.0))` and read `individual.getPropertyValue(dataProperty)`.

**Cause (read in the code).** In `OWLConcept.setPropertyValue`, an existing literal statement is only updated when `newValue instanceof String` (through `setStringValue`); any other value falls through every branch silently.

**Workaround.** `getDataPropertyStatement(p).setDoubleValue(...)`, or the other typed setters of `PropertyStatement` (used by `PartsCatalogue` of mom-challenge).

**What to do.** Write a non-String value as a typed literal (as `DataPropertyStatement.setValue` does) and keep the datatype when the value is a `String`, or raise a typed error rather than ignore the value.
