package org.ups.automatizacionestimacion.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class CleanArchitectureTest {

    private static JavaClasses importedClasses;

    private static final String BASE = "org.ups.automatizacionestimacion";

    @BeforeAll
    static void setup() {
        importedClasses = new ClassFileImporter()
                .importPackages(BASE);
    }

    @Test
    void domain_should_not_depend_on_adapter() {
        ArchRule rule = noClasses()
                .that().resideInAPackage(BASE + ".domain..")
                .should().dependOnClassesThat()
                .resideInAPackage(BASE + ".adapter..");
        rule.check(importedClasses);
    }

    @Test
    void domain_should_not_depend_on_application() {
        ArchRule rule = noClasses()
                .that().resideInAPackage(BASE + ".domain..")
                .should().dependOnClassesThat()
                .resideInAPackage(BASE + ".application..");
        rule.check(importedClasses);
    }

    @Test
    void application_should_not_depend_on_adapter() {
        ArchRule rule = noClasses()
                .that().resideInAPackage(BASE + ".application..")
                .should().dependOnClassesThat()
                .resideInAPackage(BASE + ".adapter..");
        rule.check(importedClasses);
    }

    @Test
    void domain_should_not_use_spring_annotations() {
        ArchRule rule = noClasses()
                .that().resideInAPackage(BASE + ".domain.model..")
                .or().resideInAPackage(BASE + ".domain.port..")
                .should().dependOnClassesThat()
                .resideInAPackage("org.springframework..");
        rule.check(importedClasses);
    }
}
