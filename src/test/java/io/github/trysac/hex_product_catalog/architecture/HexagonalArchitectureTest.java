package io.github.trysac.hex_product_catalog.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.core.importer.Location;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Layer rules of the hexagonal architecture, mirroring the rule set of
 * u1327-archunit-hexagonal-ddd-rules.
 *
 * <p>Only production classes are imported: the tests themselves live in the same packages but are
 * not part of the architecture under test.
 */
@AnalyzeClasses(
    packages = "io.github.trysac.hex_product_catalog",
    importOptions = HexagonalArchitectureTest.ProductionClassesOnly.class)
class HexagonalArchitectureTest {

  /** Skips test classes wherever the build directory lives (it may not be named target). */
  static final class ProductionClassesOnly implements ImportOption {
    @Override
    public boolean includes(Location location) {
      return !location.contains("/test-classes/");
    }
  }

  private static final String DOMAIN = "..hex_product_catalog.domain..";
  private static final String APPLICATION = "..hex_product_catalog.application..";
  private static final String ADAPTERS = "..hex_product_catalog.adapters..";
  private static final String BOOTSTRAP = "..hex_product_catalog.bootstrap..";

  @ArchTest
  static final ArchRule DOMAIN_IS_FRAMEWORK_FREE =
      noClasses()
          .that()
          .resideInAPackage(DOMAIN)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "io.javalin..", "com.sun..", "jakarta..", "org.junit..", "org.slf4j..");

  @ArchTest
  static final ArchRule DOMAIN_DEPENDS_ON_NOTHING_OUTWARD =
      noClasses()
          .that()
          .resideInAPackage(DOMAIN)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(APPLICATION, ADAPTERS, BOOTSTRAP);

  @ArchTest
  static final ArchRule APPLICATION_DEPENDS_ONLY_ON_DOMAIN =
      classes()
          .that()
          .resideInAPackage(APPLICATION)
          .should()
          .onlyDependOnClassesThat()
          .resideInAnyPackage(APPLICATION, DOMAIN, "java..");

  @ArchTest
  static final ArchRule DOMAIN_AND_APPLICATION_NEVER_CALL_ADAPTERS =
      noClasses()
          .that()
          .resideInAnyPackage(DOMAIN, APPLICATION)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(ADAPTERS, BOOTSTRAP);

  @ArchTest
  static final ArchRule PORTS_ARE_INTERFACES =
      classes()
          .that()
          .resideInAPackage("..hex_product_catalog.application.port..")
          .should()
          .beInterfaces();
}
