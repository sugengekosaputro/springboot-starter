package com.springboot.starter.architecture;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
		packages = "com.springboot.starter",
		importOptions = ImportOption.DoNotIncludeTests.class
)
class ArchitectureTest {

	private static final String[] IMPLEMENTATION_PACKAGES = {
			"..controller..",
			"..service..",
			"..usecase..",
			"..entity..",
			"..repository.."
	};

	private static final String[] AUTH_IMPLEMENTATION_PACKAGES = {
			"..auth.controller..",
			"..auth.service..",
			"..auth.usecase..",
			"..auth.entity..",
			"..auth.repository..",
			"..auth.config.."
	};

	private static final String[] USER_IMPLEMENTATION_PACKAGES = {
			"..user.controller..",
			"..user.service..",
			"..user.usecase..",
			"..user.entity..",
			"..user.repository.."
	};

	private static final String[] MODULE_IMPLEMENTATION_PACKAGES = {
			"..auth.controller..",
			"..auth.service..",
			"..auth.usecase..",
			"..auth.entity..",
			"..auth.repository..",
			"..auth.config..",
			"..user.controller..",
			"..user.service..",
			"..user.usecase..",
			"..user.entity..",
			"..user.repository.."
	};

	@ArchTest
	static final ArchRule client_packages_do_not_depend_on_implementation_packages = noClasses()
			.that().resideInAPackage("..client..")
			.should().dependOnClassesThat().resideInAnyPackage(IMPLEMENTATION_PACKAGES);

	@ArchTest
	static final ArchRule auth_implementation_does_not_depend_on_user_implementation = noClasses()
			.that().resideInAnyPackage(AUTH_IMPLEMENTATION_PACKAGES)
			.should().dependOnClassesThat().resideInAnyPackage(USER_IMPLEMENTATION_PACKAGES);

	@ArchTest
	static final ArchRule user_implementation_does_not_depend_on_auth_implementation = noClasses()
			.that().resideInAnyPackage(USER_IMPLEMENTATION_PACKAGES)
			.should().dependOnClassesThat().resideInAnyPackage(AUTH_IMPLEMENTATION_PACKAGES);

	@ArchTest
	static final ArchRule shared_does_not_depend_on_module_implementations = noClasses()
			.that().resideInAPackage("..shared..")
			.should().dependOnClassesThat().resideInAnyPackage(MODULE_IMPLEMENTATION_PACKAGES);

}
