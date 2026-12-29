package tech.kayys.numou.venture.architecture;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/** Executable dependency rules for the Venture ports-and-adapters boundary. */
@AnalyzeClasses(packages = "tech.kayys.numou.venture")
class HexagonalArchitectureTest {
    @ArchTest
    static final ArchRule domain_must_not_depend_on_application_or_adapters =
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("..application..", "..adapter..");

    @ArchTest
    static final ArchRule application_must_not_depend_on_adapters =
            noClasses().that().resideInAPackage("..application..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..adapter..");

    @ArchTest
    static final ArchRule inbound_ports_must_not_depend_on_services =
            noClasses().that().resideInAPackage("..application.port.in..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..application.service..");
}
