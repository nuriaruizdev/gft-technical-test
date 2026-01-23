package com.gft.candidate.challenge.architecture;

import com.gft.candidate.challenge.application.port.in.GetApplicablePricePort;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * ArchUnit tests to validate hexagonal architecture constraints after restructuring.
 */
class ArchitectureTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void setup() {
        importedClasses = new ClassFileImporter()
                .importPackages("com.gft.candidate.challenge");
    }

    @Test
    @DisplayName("Hexagonal Architecture: Domain should not depend on infrastructure")
    void domainShouldNotDependOnInfrastructure() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat()
                .resideInAPackage("..infrastructure..")
                .because("Domain layer should not depend on infrastructure in hexagonal architecture");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Hexagonal Architecture: Ports should be interfaces (only Port suffix)")
    void portsShouldBeInterfaces() {
        ArchRule rule = classes()
                .that().resideInAPackage("..application.port..")
                .and().haveSimpleNameEndingWith("Port")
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
                .resideInAnyPackage("..infrastructure.out.persistence..", "org.springframework.data..", "jakarta.persistence..")
                .because("Application layer should not depend on infrastructure details");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Hexagonal Architecture: Controllers should only depend on ports in and DTOs/domain model")
    void controllersShouldOnlyDependOnUseCases() {
        ArchRule rule = classes()
                .that().resideInAPackage("..infrastructure.in.rest.controller..")
                .and().haveSimpleNameEndingWith("Controller")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(
                        "..application.port.in..",
                        "..infrastructure.in.rest..",
                        "..domain.model..",
                        "java..",
                        "org.springframework..",
                        "io.swagger..",
                        "jakarta.validation.."
                )
                .because("Controllers should depend on inbound ports, DTOs and domain model only");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Hexagonal Architecture: Use cases should implement inbound ports")
    void useCasesShouldImplementPorts() {
        ArchRule rule = classes()
                .that().resideInAPackage("..application.usecases..")
                .and().haveSimpleNameEndingWith("UseCase")
                .should().implement(GetApplicablePricePort.class)
                .because("Use case classes should implement their inbound port interfaces");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Hexagonal Architecture: Outbound adapters should depend on outbound ports")
    void adaptersShouldDependOnPorts() {
        ArchRule rule = classes()
                .that().resideInAPackage("..infrastructure.out.persistence.adapter..")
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
                .that().resideInAPackage("..domain.model..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage("..domain.model..", "java..")
                .because("Domain models should be independent of everything except Java libraries");

        // Use cases can depend on domain models, ports, exceptions and minimal framework
        ArchRule useCaseRule = classes()
                .that().resideInAPackage("..application.usecases..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(
                        "..domain.model..",
                        "..domain.exception..",
                        "..application.port..",
                        "java..",
                        "org.springframework.stereotype.."
                )
                .because("Use cases should only depend on domain, ports, and minimal framework");

        // Ports should not depend on infrastructure
        ArchRule portsRule = noClasses()
                .that().resideInAPackage("..application.port..")
                .should().dependOnClassesThat()
                .resideInAPackage("..infrastructure..")
                .because("Ports should not depend on infrastructure");

        domainRule.check(importedClasses);
        useCaseRule.check(importedClasses);
        portsRule.check(importedClasses);
    }

    @Test
    @DisplayName("Naming Convention: Controllers should end with 'Controller'")
    void controllersShouldFollowNamingConvention() {
        ArchRule rule = classes()
                .that().resideInAPackage("..infrastructure.in.rest.controller..")
                .and().areAnnotatedWith(org.springframework.web.bind.annotation.RestController.class)
                .should().haveSimpleNameEndingWith("Controller");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Naming Convention: Use cases should end with 'UseCase'")
    void useCasesShouldFollowNamingConvention() {
        ArchRule rule = classes()
                .that().resideInAPackage("..application.usecases..")
                .and().areAnnotatedWith(org.springframework.stereotype.Service.class)
                .should().haveSimpleNameEndingWith("UseCase");

        rule.check(importedClasses);
    }
}
