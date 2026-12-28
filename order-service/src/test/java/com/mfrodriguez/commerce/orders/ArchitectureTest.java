package com.mfrodriguez.commerce.orders;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/** The hexagon as a test: the build breaks if a dependency points outwards. */
class ArchitectureTest {

    private static final String BASE = "com.mfrodriguez.commerce.orders";

    private final JavaClasses code = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(BASE);

    @Test
    void domainDependsOnlyOnTheJdk() {
        classes().that().resideInAPackage(BASE + ".domain..")
                .should().onlyDependOnClassesThat().resideInAnyPackage(BASE + ".domain..", "java..")
                .check(code);
    }

    @Test
    void applicationDependsOnlyOnTheDomain() {
        classes().that().resideInAPackage(BASE + ".application..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(BASE + ".application..", BASE + ".domain..", "java..")
                .check(code);
    }

    @Test
    void incomingAndOutgoingAdaptersDoNotKnowEachOther() {
        noClasses().that().resideInAPackage(BASE + ".adapter.in..")
                .should().dependOnClassesThat().resideInAPackage(BASE + ".adapter.out..")
                .check(code);
        noClasses().that().resideInAPackage(BASE + ".adapter.out..")
                .should().dependOnClassesThat().resideInAPackage(BASE + ".adapter.in..")
                .check(code);
    }
}
