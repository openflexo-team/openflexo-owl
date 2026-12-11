/**
 * 
 * Copyright (c) 2026, Openflexo
 * 
 * This file is part of Flexodiagram, a component of the software infrastructure 
 * developed at Openflexo.
 * 
 * 
 * Openflexo is dual-licensed under the European Union Public License (EUPL, either 
 * version 1.1 of the License, or any later version ), which is available at 
 * https://joinup.ec.europa.eu/software/page/eupl/licence-eupl
 * and the GNU General Public License (GPL, either version 3 of the License, or any 
 * later version), which is available at http://www.gnu.org/licenses/gpl.html .
 * 
 * You can redistribute it and/or modify under the terms of either of these licenses
 * 
 * If you choose to redistribute it and/or modify under the terms of the GNU GPL, you
 * must include the following additional permission.
 *
 *          Additional permission under GNU GPL version 3 section 7
 *
 *          If you modify this Program, or any covered work, by linking or 
 *          combining it with software containing parts covered by the terms 
 *          of EPL 1.0, the licensors of this Program grant you additional permission
 *          to convey the resulting work. * 
 * 
 * This software is distributed in the hope that it will be useful, but WITHOUT ANY 
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A 
 * PARTICULAR PURPOSE. 
 *
 * See http://www.openflexo.org/license.html for details.
 * 
 * 
 * Please contact Openflexo (openflexo-contacts@openflexo.org)
 * or visit www.openflexo.org if you need additional information.
 * 
 */

package org.openflexo.technologyadapter.owl.fml;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.openflexo.foundation.fml.ElementImportDeclaration;
import org.openflexo.foundation.fml.FMLCompilationUnit;
import org.openflexo.foundation.fml.FMLTechnologyAdapter;
import org.openflexo.foundation.fml.action.CreateElementImport;
import org.openflexo.foundation.fml.rm.CompilationUnitResource;
import org.openflexo.foundation.fml.rm.CompilationUnitResourceFactory;
import org.openflexo.foundation.resource.DirectoryResourceCenter;
import org.openflexo.foundation.resource.FileSystemBasedResourceCenter;
import org.openflexo.foundation.resource.SaveResourceException;
import org.openflexo.foundation.test.OpenflexoTestCase;
import org.openflexo.pamela.exceptions.ModelDefinitionException;
import org.openflexo.rm.ResourceLocator;
import org.openflexo.technologyadapter.owl.OWLTechnologyAdapter;
import org.openflexo.technologyadapter.owl.model.OWLClass;
import org.openflexo.technologyadapter.owl.rm.OWLOntologyResource;
import org.openflexo.test.OrderedRunner;
import org.openflexo.test.TestOrder;

/**
 * Imports classes of an OWL ontology in an FML unit with {@link CreateElementImport} (CORE-F-32): the import of the ontology and of the
 * class, the default and chosen aliases, the refused aliases, an anonymous import, and the classes found again when the saved unit is
 * read by a fresh service manager
 * 
 * @author sylvain
 * 
 */
@RunWith(OrderedRunner.class)
public class TestCreateOWLElementImport extends OpenflexoTestCase {

	private static final String UNIT_URI = "http://openflexo.org/test/TestResourceCenter/OWLElementImport.fml";
	private static final String ANIMALS_URI = "http://openflexo.org/test/animals";
	private static final String MY_ANIMALS_URI = "http://openflexo.org/test/myanimals";

	private static DirectoryResourceCenter resourceCenter;
	private static CompilationUnitResource unitResource;
	private static OWLOntologyResource animals;
	private static OWLClass cat;
	private static OWLClass mouse;

	private static CreateElementImport makeAction(FMLCompilationUnit unit) {
		return CreateElementImport.actionType.makeNewAction(unit, null, null);
	}

	@Test
	@TestOrder(1)
	public void testImportOWLClass() throws SaveResourceException, ModelDefinitionException, IOException {
		instanciateTestServiceManager(OWLTechnologyAdapter.class);
		OWLTechnologyAdapter owlTA = serviceManager.getTechnologyAdapterService().getTechnologyAdapter(OWLTechnologyAdapter.class);
		resourceCenter = makeNewDirectoryResourceCenter();

		FMLTechnologyAdapter fmlTA = serviceManager.getTechnologyAdapterService().getTechnologyAdapter(FMLTechnologyAdapter.class);
		CompilationUnitResourceFactory factory = fmlTA.getCompilationUnitResourceFactory();
		unitResource = factory.makeTopLevelCompilationUnitResource("OWLElementImport", UNIT_URI,
				fmlTA.getGlobalRepository(resourceCenter).getRootFolder(), true);
		FMLCompilationUnit unit = unitResource.getLoadedResourceData();

		animals = (OWLOntologyResource) serviceManager.getResourceManager().getResource(ANIMALS_URI);
		assertNotNull(animals);
		cat = (OWLClass) animals.findObject("Cat", null);
		mouse = (OWLClass) animals.findObject("Mouse", null);
		assertNotNull(cat);
		assertNotNull(mouse);

		CreateElementImport action = makeAction(unit);
		action.setTechnologyAdapter(owlTA);
		assertTrue(action.getAvailableResourceTypes().contains(OWLOntologyResource.class));
		action.setResourceType(OWLOntologyResource.class);
		assertEquals("please_choose_a_resource", action.getInvalidityReason());
		action.setResource(animals);
		assertTrue(action.isResourceAliasEditable());
		assertEquals(CreateElementImport.getDefaultResourceAlias(animals), action.getResourceAlias());
		assertEquals("please_choose_an_element_to_import", action.getInvalidityReason());

		// A class of another ontology
		OWLOntologyResource myAnimals = (OWLOntologyResource) serviceManager.getResourceManager().getResource(MY_ANIMALS_URI);
		if (myAnimals != null) {
			action.setElement((OWLClass) myAnimals.findObject("Cat", null));
			assertEquals("the_element_does_not_belong_to_the_resource", action.getInvalidityReason());
		}

		action.setElement(cat);
		assertEquals("Cat", cat.getLocalIdentifier());
		// The alias defaults to the one ensureElementImport would give
		assertEquals(CreateElementImport.getDefaultAlias(cat), action.getAlias());
		action.setResourceAlias("ANIMALS");
		action.setAlias("ANIMALS");
		assertEquals("the_element_alias_and_the_resource_alias_must_differ", action.getInvalidityReason());
		action.setResourceAlias("2Animals");
		assertEquals("the_alias_of_the_resource_must_be_a_valid_identifier", action.getInvalidityReason());
		action.setResourceAlias("");
		assertEquals("please_choose_an_alias_for_the_resource", action.getInvalidityReason());
		action.setResourceAlias("ANIMALS");
		action.setAlias("CAT");
		assertNull(action.getInvalidityReason());

		action.doAction();
		assertTrue(action.hasActionExecutionSucceeded());
		assertSame(cat, action.getNewImportDeclaration().getReferencedObject());
		assertSame(cat, unit.getElementImport("CAT").getReferencedObject());
		assertSame(animals.getLoadedResourceData(), unit.getElementImport("ANIMALS").getReferencedObject());
		// No use is declared: an import does not need one
		assertTrue(unit.getUseDeclarations().isEmpty());

		String fml = unit.getFMLPrettyPrint();
		assertFalse(fml, fml.contains("use "));
		assertTrue(fml, fml.contains("import OWLOntology ANIMALS from "));
		assertTrue(fml, fml.contains("import OWLClass CAT from [ANIMALS:\"Cat\"];"));
	}

	@Test
	@TestOrder(2)
	public void testRefusedImports() {
		FMLCompilationUnit unit = unitResource.getCompilationUnit();
		int importCount = unit.getElementImports().size();

		CreateElementImport twice = makeAction(unit);
		twice.setResource(animals);
		twice.setElement(cat);
		assertEquals("this_element_is_already_imported", twice.getInvalidityReason());
		twice.doAction();
		assertTrue(twice.hasActionExecutionFailed());

		CreateElementImport other = makeAction(unit);
		other.setResource(animals);
		// The ontology is already imported under an alias: it is kept, and not editable
		assertFalse(other.isResourceAliasEditable());
		assertEquals("ANIMALS", other.getResourceAlias());
		other.setElement(mouse);
		other.setAlias("1Mouse");
		assertEquals("the_alias_of_the_element_must_be_a_valid_identifier", other.getInvalidityReason());
		other.setAlias("from");
		assertEquals("the_alias_of_the_element_must_not_be_a_keyword", other.getInvalidityReason());
		other.setAlias("null");
		assertEquals("the_alias_of_the_element_must_not_be_a_keyword", other.getInvalidityReason());
		other.setAlias("CAT");
		assertEquals("the_alias_of_the_element_is_already_used", other.getInvalidityReason());
		other.setAlias("ANIMALS");
		assertEquals("the_alias_of_the_element_is_already_used", other.getInvalidityReason());
		for (int i = 0; i < unit.getNamespaces().size(); i++) {
			other.setAlias(unit.getNamespaces().get(i).getAbbrev());
			assertEquals("the_alias_of_the_element_is_already_used", other.getInvalidityReason());
		}
		other.setAlias("");
		assertEquals("please_choose_an_alias_for_the_element", other.getInvalidityReason());

		assertEquals(importCount, unit.getElementImports().size());
	}

	@Test
	@TestOrder(3)
	public void testImportAnonymous() throws SaveResourceException {
		FMLCompilationUnit unit = unitResource.getCompilationUnit();
		int importCount = unit.getElementImports().size();
		CreateElementImport action = makeAction(unit);
		action.setResource(animals);
		action.setElement(mouse);
		// Anonymous: the alias, even an invalid one, is ignored
		action.setAlias("1Ignored");
		action.setAnonymous(true);
		assertNull(action.getInvalidityReason());

		action.doAction();
		assertTrue(action.hasActionExecutionSucceeded());
		ElementImportDeclaration declaration = action.getNewImportDeclaration();
		assertNull(declaration.getAbbrev());
		assertSame(mouse, declaration.getReferencedObject());
		// The import of the ontology is reused
		assertEquals(importCount + 1, unit.getElementImports().size());
		String fml = unit.getFMLPrettyPrint();
		assertTrue(fml, fml.contains("import [ANIMALS:\"Mouse\"];"));

		unitResource.save();
	}

	/**
	 * The classes are found again, by their name, in a fresh service manager reading the saved unit
	 */
	@Test
	@TestOrder(4)
	public void testReload() throws IOException {
		File unitDir = ResourceLocator.retrieveResourceAsFile(unitResource.getDirectory());

		instanciateTestServiceManager(OWLTechnologyAdapter.class);
		resourceCenter = makeNewDirectoryResourceCenter();
		copyIntoResourceCenter(unitDir, (FileSystemBasedResourceCenter) resourceCenter);

		CompilationUnitResource reloaded = serviceManager.getVirtualModelLibrary().getCompilationUnitResource(UNIT_URI);
		assertNotNull(reloaded);
		FMLCompilationUnit unit = reloaded.getCompilationUnit();
		assertNotNull(unit);

		ElementImportDeclaration catImport = unit.getElementImport("CAT");
		assertNotNull(unit.getFMLPrettyPrint(), catImport);
		assertTrue(String.valueOf(catImport.getReferencedObject()), catImport.getReferencedObject() instanceof OWLClass);
		assertEquals("Cat", ((OWLClass) catImport.getReferencedObject()).getName());

		boolean mouseFound = false;
		for (ElementImportDeclaration declaration : unit.getElementImports()) {
			if (declaration.getAbbrev() == null && declaration.getReferencedObject() instanceof OWLClass
					&& "Mouse".equals(((OWLClass) declaration.getReferencedObject()).getName())) {
				mouseFound = true;
			}
		}
		assertTrue(unit.getFMLPrettyPrint(), mouseFound);
	}

}
