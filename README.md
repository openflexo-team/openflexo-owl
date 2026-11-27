# openflexo-owl — OWL technology adapter

**Status:** Active <!-- Active · Frozen · POC · Deprecated · Retired: same as TA-CATALOG.md -->

Connects FML to OWL ontologies: classes, individuals, properties and statements are read, created and played by roles.

| | |
|---|---|
| Technology | OWL ontologies, through Apache Jena |
| Libraries | `guava` 33.7.2-jre, `jena-arq` 5.6.0, `jena-core` 5.6.0 |
| Family | `DOC` · `R/W` (see the classification of `openflexo-technology-adapters/TA-CATALOG.md`) |
| Resource factories | `OWLOntologyResourceFactory` (.owl) |
| Test resource center | `http://openflexo.org/owl-test` |

## FML surface

| Model slot | FML name | Roles | Edition actions and behaviours | Fetch requests |
|---|---|---|---|---|
| `OWLModelSlot` | `OWLModelSlot` | `OWLIndividualRole`, `OWLClassRole`, `OWLDataPropertyRole`, `OWLObjectPropertyRole`, `OWLPropertyRole`, `DataPropertyStatementRole`, `ObjectPropertyStatementRole`, `SubClassStatementRole`, `TypeStatementRole` | `CreateOWLResource`, `AddOWLIndividual`, `AddOWLClass`, `AddOWLDataProperty`, `AddDataPropertyStatement`, `AddObjectPropertyStatement`, `AddRestrictionStatement`, `AddSubClassStatement`, `AddTypeStatement` | `SelectOWLClass`, `SelectOWLIndividual`, `SelectOWLObjectProperty`, `SelectUniqueOWLClass`, `SelectUniqueOWLObjectProperty` |

## Example

From the test resource center (`TestFMLPrettyPrint1/Step1Normalized.fml`):

```fml
use org.openflexo.technologyadapter.owl.OWLModelSlot as OWL;

import org.openflexo.technologyadapter.owl.model.OWLOntology;
import org.openflexo.technologyadapter.owl.model.OWLClass;

import OWLOntology ANIMALS from ["http://openflexo.org/test/animals"];
import OWLClass MOUSE from [ANIMALS:"Mouse"];

public model MyModel {
	OWLOntology ontology with OWLModelSlot(importedOntology=ANIMALS);

	foo() {
		OWL::AddOWLIndividual(ontologyClass=MOUSE,individualName="myIndividual") in ontology;
	}
}
```

## Modules

| Module | Content |
|---|---|
| `owl-ta` | adapter, model slots, resources, domain model, dictionaries |
| `owl-ta-ui` | controller, icons, module views, inspectors |
| `owl-ta-test` | tests |
| `owl-ta-test-rc` | test resource center |
| `owl-ta-rc` | resource center shipped with the adapter |

## Build and test

From `openflexo-dev` (local sources of the whole platform):

    ./gradlew --continue :openflexo-owl:owl-ta-test:cleanTest :openflexo-owl:owl-ta-test:test

Tests run with `ignoreFailures = true`: read the `Results:` line, not the exit status.

## Known defects and backlog

- Known defects: [KNOWN_DEFECTS.md](KNOWN_DEFECTS.md) (`OWL-D-<n>`), fixed ones in [FIXED_DEFECTS.md](FIXED_DEFECTS.md).
- Features, evolutions and user requests: [BACKLOG.md](BACKLOG.md) (`OWL-F-<n>`).
- Issues: https://github.com/openflexo-team/openflexo-owl/issues

## License

Dual-licensed under the EUPL (1.1 or later) and the GNU GPL (3 or later), as stated in the header of each source file;
[LICENSE](LICENSE) holds the text of the GPL.
