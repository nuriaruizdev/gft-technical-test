package com.gft.candidate.challenge.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * ArchUnit tests to validate hexagonal architecture constraints.
 */
class ArchitectureTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void setup() {
        importedClasses = new ClassFileImporter()
                .importPackages("com.gft.candidate.challenge");
    }

    @Test
    @DisplayName("Hexagonal Architecture: Domain should not depend on adapters")
    void domainShouldNotDependOnAdapters() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..application.domain..")
                .should().dependOnClassesThat()
                .resideInAPackage("..adapter..")
                .because("Domain layer should not depend on adapters in hexagonal architecture");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Hexagonal Architecture: Ports should be interfaces")
    void portsShouldBeInterfaces() {
        ArchRule rule = classes()
                .that().resideInAPackage("..application.port..")
                .and().haveSimpleNameEndingWith("Port")
                .or().haveSimpleNameEndingWith("UseCase")
                .should().beInterfaces()
                .because("Ports in hexagonal architecture should be interfaces");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Hexagonal Architecture: Application layer should not depend on infrastructure")
    void applicationShouldNotDependOnInfrastructure() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..application..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("..adapter.out.persistence..", "org.springframework.data..", "jakarta.persistence..")
                .because("Application layer should not depend on infrastructure details");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Hexagonal Architecture: Controllers should only depend on use cases (ports in)")
    void controllersShouldOnlyDependOnUseCases() {
        ArchRule rule = classes()
                .that().resideInAPackage("..adapter.in.web..")
                .and().haveSimpleNameEndingWith("Controller")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(
                        "..application.port.in..",
                        "..adapter.in.web..",
                        "java..",
                        "org.springframework..",
                        "io.swagger..",
                        "jakarta.validation.."
                )
                .because("Controllers should only depend on inbound ports, not on domain models");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Hexagonal Architecture: Services should implement use cases")
    void servicesShouldImplementUseCases() {
        ArchRule rule = classes()
                .that().resideInAPackage("..application.domain.service..")
                .and().haveSimpleNameEndingWith("Service")
                .should().implement(com.gft.candidate.challenge.application.port.in.GetApplicablePriceUseCase.class)
                .because("Services should implement use case interfaces");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Hexagonal Architecture: Adapters should depend on ports")
    void adaptersShouldDependOnPorts() {
        ArchRule rule = classes()
                .that().resideInAPackage("..adapter.out..")
                .and().haveSimpleNameEndingWith("Adapter")
                .should().dependOnClassesThat()
                .resideInAPackage("..application.port.out..")
                .because("Outbound adapters should depend on outbound port interfaces");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Hexagonal Architecture: Onion Architecture validation")
    void validateOnionArchitecture() {
        // Domain models can only depend on java.* and other domain models
        ArchRule domainRule = classes()
                .that().resideInAPackage("..application.domain.model..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage("..application.domain.model..", "java..")
                .because("Domain models should be independent of everything except Java libraries");

        // Domain services can depend on domain models, ports, and Java
        ArchRule serviceRule = classes()
                .that().resideInAPackage("..application.domain.service..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(
                        "..application.domain.model..",
                        "..application.domain.service..",
                        "..application.domain.exception..",
                        "..application.port..",
                        "java..",
                        "org.springframework.stereotype.."
                )
                .because("Domain services should only depend on domain, ports, and minimal framework");

        // Ports should not depend on adapters
        ArchRule portsRule = noClasses()
                .that().resideInAPackage("..application.port..")
                .should().dependOnClassesThat()
                .resideInAPackage("..adapter..")
                .because("Ports should not depend on adapters");

        domainRule.check(importedClasses);
        serviceRule.check(importedClasses);
        portsRule.check(importedClasses);
    }

    @Test
    @DisplayName("Naming Convention: Controllers should end with 'Controller'")
    void controllersShouldFollowNamingConvention() {
        ArchRule rule = classes()
                .that().resideInAPackage("..adapter.in.web..")
                .and().areAnnotatedWith(org.springframework.web.bind.annotation.RestController.class)
                .should().haveSimpleNameEndingWith("Controller");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Naming Convention: Services should end with 'Service'")
    void servicesShouldFollowNamingConvention() {
        ArchRule rule = classes()
                .that().resideInAPackage("..application.domain.service..")
                .and().areAnnotatedWith(org.springframework.stereotype.Service.class)
                .should().haveSimpleNameEndingWith("Service");

        rule.check(importedClasses);
    }
}
