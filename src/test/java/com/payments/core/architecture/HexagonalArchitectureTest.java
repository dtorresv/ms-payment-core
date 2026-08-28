package com.payments.core.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
        packages = "com.payments.core",
        importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    @ArchTest
    static final ArchRule domainShouldNotDependOnOtherLayers =
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("..adapter..", "..application..", "..config..");

    @ArchTest
    static final ArchRule domainShouldNotDependOnSpringOrKafka =
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("org.springframework..", "org.apache.kafka..");

    @ArchTest
    static final ArchRule applicationShouldNotDependOnAdapters =
            noClasses().that().resideInAPackage("..application..")
                    .should().dependOnClassesThat().resideInAPackage("..adapter..");

    @ArchTest
    static final ArchRule useCasesShouldBeNamedConsistently =
            classes().that().resideInAPackage("..application.usecase..")
                    .should().haveSimpleNameEndingWith("UseCase");

    @ArchTest
    static final ArchRule outboundPortsShouldBeInterfaces =
            classes().that().resideInAPackage("..application.port.out..")
                    .should().beInterfaces();
}
